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
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.zou.dto.OrderDto;
import org.zou.util.AssertUtil;
import org.zou.util.OrderNoUtil;
import org.zou.web.constant.OrderStauts;
import org.zou.web.mapper.*;
import org.zou.web.model.*;
import org.zou.web.service.ISubscriptionsService;
import org.zou.web.service.IVipOrderService;
import org.zou.web.service.OrderService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zou
 * @since 2026-02-10
 */
@Service
@Slf4j
public class OrdersServiceImpl extends ServiceImpl<OrdersMapper, Orders> implements OrderService {

    @Autowired
    private LevelsMapper vipTypeMapper;

    @Autowired
    private OrdersMapper vipOrderMapper;

    @Value("${alipay.notifyUrl}")
    private String notifyUrl;

    @Autowired
    private AlipayClient alipayClient;

    @Autowired
    private ISubscriptionsService iSubscriptionsService;
    @Autowired
    private PaymentsMapper paymentsMapper;

    @Autowired
    private LevelsMapper levelsMapper;


    /**
     * 创建订单
     * @param orderDto
     * @param userId
     * @return
     */
    @Override
    @Transactional
    public Orders createVipOrder(OrderDto orderDto, Long userId) {
        // 获取会员类型信息
        Levels levels = vipTypeMapper.selectById(orderDto.getLevelId());
        AssertUtil.Null(levels, 500, "会员类型不存在");
        // 生成新订单
        String orderNo = OrderNoUtil.generate("ORD");
        Orders orders = new Orders();
        // 订单号
        orders.setOrderNo(orderNo);
        // 价格
        orders.setAmount(levels.getPrice());
        // 用户ID
        orders.setClientId(userId);
        // 订阅等级
        orders.setLevelId(orderDto.getLevelId());
        // 状态：待支付 0
        orders.setStatus("0");
        // 保存订单信息
        vipOrderMapper.insert(orders);
        String payQrCode = createPayQrCode(orders);
        // 生成支付表信息
        Payments payments = new Payments();
        // 支付金额
        payments.setAmount(orders.getAmount());
        // 用户ID
        payments.setClientId(orders.getClientId());
        // 支付状态 0 待支付
        payments.setStatus(OrderStauts.ORDERSTATUS_APYING);
        // 订单表ID
        payments.setOrderId(orders.getId());
        // 支付方式：1=阿里支付
        payments.setPaymentMethod(OrderStauts.PAYMENT_ALI);
        // 支付url
        payments.setQrCodeUrl(payQrCode);
        // 保存支付信息
        paymentsMapper.insert(payments);
//        System.out.println("payQrCode=" + payQrCode);
        return orders;
    }

    /**
     * 通过订单ID 获取订单信息
     * @param outTradeNo
     * @return
     */
    @Override
    public Orders getOrderByOutTradeNo(String outTradeNo) {
        LambdaQueryWrapper<Orders> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Orders::getOrderNo,outTradeNo);
        return baseMapper.selectOne(wrapper);
    }

    /**
     * 更新订单支付状态
     * @param order
     * @return
     */
    @Override
    @Transactional
    public boolean updateOrderStatus(Orders order) {
        // 1. 前置校验：订单号、状态非空
        String orderNo = order.getOrderNo();
        Assert.notBlank(orderNo  ,"更新订单状态失败：参数为空");
        Orders vipOrder = getOrderByOutTradeNo(orderNo);
        Assert.isTrue(vipOrder!=null,"没有找到该订单");
        // 2. 金额校验（可选：防止金额篡改）
        if (vipOrder != null && order.getAmount() != null) {
            BigDecimal orderAmount = vipOrder.getAmount();
            BigDecimal payAmount =  order.getAmount() ;
            Assert.isTrue(orderAmount.compareTo(payAmount) == 0,"订单金额与支付金额不符：订单号=" + order.getOrderNo() + "，订单金额=" + orderAmount + "，支付金额=" + payAmount);
        }

        LambdaUpdateWrapper<Orders> updateWrapper = new LambdaUpdateWrapper<>();
        // 2. 设置要更新的字段：状态、支付宝交易号、付款时间、更新时间
                updateWrapper
                .set(Orders::getStatus, OrderStauts.ORDERSTATUS_PUBLISHED) // 更新订单状态
               // .set(Orders::getAlipayTradeNo, order.getAlipayTradeNo()) // 记录支付宝交易号
               //  .set(Orders::getPayTime, now) // 付款时间
               //  .set(Orders::getUpdateAt, now) // 手动更新时间（若未配置自动填充）
                // 3. 条件：订单号匹配 + 仅更新待付款订单（幂等性保障，防止重复更新）
                .eq(Orders::getOrderNo, orderNo)
                .eq(Orders::getStatus, "0"); // 只更待付款 0

        // 4. 执行更新（返回是否更新成功）
        boolean updateSuccess = this.update(updateWrapper);
        Assert.isTrue(updateSuccess,"订单状态更新失败：订单号= " + orderNo +  "（可能已付款/订单不存在）");
        System.out.println("订单状态更新成功：订单号=" + orderNo + "，新状态=1"  );

        // 更新支付表信息
        LambdaUpdateWrapper<Payments> paymentWrapper = new LambdaUpdateWrapper<>();
        // 更新订单状态
        paymentWrapper.set(Payments::getStatus,OrderStauts.ORDERSTATUS_PUBLISHED);
        // 更新阿里支付订单号
        paymentWrapper.set(Payments::getTransactionId,order.getAlipayTradeNo());
        paymentWrapper.eq(Payments::getOrderId,vipOrder.getId());
        int paymentSuccess = paymentsMapper.update(paymentWrapper);
        Assert.isTrue(paymentSuccess > 0,"支付表状态更新失败：订单号= " + orderNo +  "（可能已付款/订单不存在）");
        System.out.println("订单状态更新成功：订单号=" + orderNo + "，新状态=1"  );

        // 查询是否第一次订阅
        Long userId = vipOrder.getClientId();
        Subscriptions subscriptions = iSubscriptionsService.getSubscripByUserId(userId);

        // 通过获取等级延期天数

        Levels levels = levelsMapper.selectById(vipOrder.getLevelId());

        // 计算订阅过期时间
        OffsetDateTime offsetDateTime = iSubscriptionsService.calcExpires(subscriptions, Long.valueOf(levels.getDurationDays()));
        vipOrder.setEndTime(offsetDateTime);

        // 如果没有则新增订阅信息
        if (subscriptions == null) {
            // 如果第一次订阅开始时间就是今天
            vipOrder.setStartsAt(OffsetDateTime.now());
            log.info("新增订阅");
            iSubscriptionsService.insertSubscrip(vipOrder);

        }else{
            // 非第一次则更新订阅过期时间,状态,vip等级
            log.info("更新订阅");
            iSubscriptionsService.updateSubscrip(subscriptions,vipOrder);
        }


        log.info("计算后订阅时间:{}" ,   offsetDateTime);
        return updateSuccess;
    }

    /**
     * 生成二维码
     */
    private String createPayQrCode(Orders order){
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
                // 务必打印这两个字段！
                String errCode = response.getCode();
                String errMsg = response.getMsg();
                String subMsg = response.getSubMsg(); // 子错误码，通常包含具体原因

                System.out.println("=== 支付宝正式环境报错 ===");
                System.out.println("Code: " + errCode);
                System.out.println("Msg: " + errMsg);
                System.out.println("SubMsg: " + subMsg);
                System.out.println("Body: " + response.getBody());
                throw new RuntimeException("生成支付二维码失败：" + response.getMsg());
            }
        } catch (AlipayApiException e) {

            throw new RuntimeException("支付宝接口调用失败：" + e.getErrMsg());
        }
    }


}
