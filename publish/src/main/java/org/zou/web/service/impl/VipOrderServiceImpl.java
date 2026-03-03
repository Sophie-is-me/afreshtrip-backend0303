package org.zou.web.service.impl;

import cn.hutool.core.lang.Assert;
import cn.hutool.json.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.request.AlipayTradePrecreateRequest;
import com.alipay.api.response.AlipayTradePrecreateResponse;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.zou.dto.OrderDto;
import org.zou.util.AssertUtil;
import org.zou.util.OrderNoUtil;
import org.zou.web.mapper.SubscriptionsMapper;
import org.zou.web.mapper.VipOrderMapper;
import org.zou.web.mapper.VipTypeMapper;
import org.zou.web.model.Subscriptions;
import org.zou.web.model.VipOrder;
import org.zou.web.model.VipType;
import org.zou.web.service.ISubscriptionsService;
import org.zou.web.service.IVipOrderService;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zou
 * @since 2026-02-10
 */
@Service
public class VipOrderServiceImpl extends ServiceImpl<VipOrderMapper, VipOrder> implements IVipOrderService {

    @Autowired
    private VipTypeMapper vipTypeMapper;

    @Autowired
    private VipOrderMapper vipOrderMapper;

    @Value("${alipay.notifyUrl}")
    private String notifyUrl;

    @Autowired
    private AlipayClient alipayClient;

    @Autowired
    private ISubscriptionsService iSubscriptionsService;

    @Override
    public VipOrder createVipOrder(OrderDto orderDto, Long userId) {
        // 1. 获取会员类型信息
        VipType vipType = vipTypeMapper.selectOne(
                new LambdaQueryWrapper<VipType>().eq(VipType::getTypeCode, orderDto.getVipTypeCode())
        );
        AssertUtil.Null(vipType, 500, "会员类型不存在");

        // 2. 查询用户最近一条未过期会员订单
        VipOrder lastOrder = vipOrderMapper.selectOne(new LambdaQueryWrapper<VipOrder>()
                .eq(VipOrder::getUserId, userId)
                .eq(VipOrder::getStatus, 1) // 已支付状态(1 表示已生效 0表示未生效）
                .orderByDesc(VipOrder::getEndTime)
                .last("LIMIT 1")
        );

        LocalDateTime startTime = LocalDateTime.now();
        // 如果上一个会员还没过期，从上次结束时间开始续期
        if (lastOrder != null && lastOrder.getEndTime().isAfter(LocalDateTime.now())) {
            startTime = lastOrder.getEndTime();
        }

        // 3. 计算新会员结束时间
        LocalDateTime endTime = startTime.plusDays(vipType.getDurationDays());

        // 4. 生成新订单
        String ord = OrderNoUtil.generate("ORD");
        VipOrder vipOrder = new VipOrder();
        vipOrder.setVipTypeId(vipType.getId());


        vipOrder.setUserId(userId);
        vipOrder.setVipTypeId(vipType.getId());
        vipOrder.setOrderNo(ord);
        vipOrder.setAmount(vipType.getPrice());
        vipOrder.setStatus(0) ;// 待支付
        vipOrder.setPayType(1) ;// 支付宝
        vipOrder.setStartTime(startTime);
        vipOrder .setEndTime(endTime);
        vipOrderMapper.insert(vipOrder);
        String payQrCode = createPayQrCode(vipOrder);
        System.out.println("payQrCode=" + payQrCode);
        return vipOrder;
    }

    /**
     * 通过订单ID 获取订单信息
     * @param outTradeNo
     * @return
     */
    @Override
    public VipOrder getOrderByOutTradeNo(String outTradeNo) {
        LambdaQueryWrapper<VipOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VipOrder::getOrderNo,outTradeNo);
        return baseMapper.selectOne(wrapper);
    }

    /**
     * 更新订单支付状态
     * @param order
     * @return
     */
    @Override
    @Transactional
    public boolean updateOrderStatus(VipOrder order) {
        // 1. 前置校验：订单号、状态非空
        String orderNo = order.getOrderNo();
        Assert.notBlank(orderNo  ,"更新订单状态失败：参数为空");
        VipOrder vipOrder = getOrderByOutTradeNo(orderNo);
        Assert.isTrue(vipOrder!=null,"没有找到该订单");
        // 2. 金额校验（可选：防止金额篡改）
        if (vipOrder != null && order.getAmount() != null) {
            BigDecimal orderAmount = vipOrder.getAmount();
            BigDecimal payAmount =  order.getAmount() ;
            Assert.isTrue(orderAmount.compareTo(payAmount) == 0,"订单金额与支付金额不符：订单号=" + order.getOrderNo() + "，订单金额=" + orderAmount + "，支付金额=" + payAmount);
        }
        LocalDateTime now = LocalDateTime.now();
        LambdaUpdateWrapper<VipOrder> updateWrapper = new LambdaUpdateWrapper<>();
        // 2. 设置要更新的字段：状态、支付宝交易号、付款时间、更新时间
                updateWrapper
                .set(VipOrder::getStatus, 1) // 更新订单状态
                .set(VipOrder::getAlipayTradeNo, order.getAlipayTradeNo()) // 记录支付宝交易号
                .set(VipOrder::getPayTime, now) // 付款时间
                .set(VipOrder::getUpdateAt, now) // 手动更新时间（若未配置自动填充）
                // 3. 条件：订单号匹配 + 仅更新待付款订单（幂等性保障，防止重复更新）
                .eq(VipOrder::getOrderNo, orderNo)
                .eq(VipOrder::getStatus, 0); // 只更待付款 0

        // 4. 执行更新（返回是否更新成功）
        boolean updateSuccess = this.update(updateWrapper);
        Assert.isTrue(updateSuccess,"订单状态更新失败：订单号= " + orderNo +  "（可能已付款/订单不存在）");
        System.out.println("订单状态更新成功：订单号=" + orderNo + "，新状态=1"  );

        // 5.更新用户订阅表
        // 查询是否有用户订阅
        Long userId = vipOrder.getUserId();
        Subscriptions subscriptions = iSubscriptionsService.getSubscripByUserId(userId);
        // 如果没有则新增订阅信息
        if (subscriptions == null) {
            iSubscriptionsService.insertSubscrip(vipOrder);
        }else{
            // 如果有更新订阅时间,状态,vip等级
            iSubscriptionsService.updateSubscrip(subscriptions,vipOrder);
        }

        return updateSuccess;
    }

    /**
     * 生成二维码
     */
    private String createPayQrCode(VipOrder order){
        AlipayTradePrecreateRequest request = new AlipayTradePrecreateRequest();
        // 异步通知地址（支付宝付款后回调）
        request.setNotifyUrl(notifyUrl);

        // 组装业务参数（必须传商城订单号out_trade_no）
        JSONObject bizContent = new JSONObject();
        bizContent.put("out_trade_no", order.getOrderNo()); // 商城订单号（核心）
        bizContent.put("total_amount", order.getAmount()); // 订单金额（元）
        bizContent.put("subject", "vip订单会员卡" ); // 订单标题
        bizContent.put("timeout_express", "30m"); // 付款超时时间（30分钟）
        request.setBizContent(bizContent.toString());
        try {
            AlipayTradePrecreateResponse response = alipayClient.execute(request);
            if (response.isSuccess()) {
                order.setPayQrCode(response.getQrCode());
                // 支付宝返回二维码链接，前端用这个链接生成二维码
                return response.getQrCode(); // 示例：https://qr.alipay.com/baxxxxxxxx
            } else {
                throw new RuntimeException("生成支付二维码失败：" + response.getMsg());
            }
        } catch (AlipayApiException e) {
            throw new RuntimeException("支付宝接口调用失败：" + e.getErrMsg());
        }
    }


}
