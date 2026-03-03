package org.zou.publish.service.impl;

import cn.hutool.core.lang.Assert;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.zou.dto.PublishDto;
import org.zou.publish.constant.OrderStauts;
import org.zou.publish.model.AccountDetails;
import org.zou.publish.model.OrderFinish;
import org.zou.publish.model.Publish;
import org.zou.publish.mapper.PublishMapper;
import org.zou.publish.model.WxAccount;
import org.zou.publish.service.*;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.zou.publish.vo.PublishListVo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zou
 * @since 2025-08-25
 */
@Service
public class PublishServiceImpl extends ServiceImpl<PublishMapper, Publish> implements IPublishService {

    // 服务类型Map
    private static Map<String,String> serverTypeMap;

    private static BigDecimal tipRatio = new java.math.BigDecimal("0.8");
    /**
     * 个人账户明细
     */
    @Autowired
    private IAccountDetailsService iAccountDetailsService;

    /**
     * 个人账户
     */
    @Autowired
    private IWxAccountService iWxAccountService;

    static {
        serverTypeMap = new HashMap<>();
        serverTypeMap.put("1","取快递");
        serverTypeMap.put("2","帮我买");
        serverTypeMap.put("5","物归原主");
        serverTypeMap.put("6","求助信息");
        serverTypeMap.put("7","技能服务");
        serverTypeMap.put("8","清洁服务");
        serverTypeMap.put("10","转卖");
        serverTypeMap.put("11","求购");
    }

    private static Map<String,String> orderStautsMap;

    static {
        orderStautsMap = new HashMap<>();
        orderStautsMap.put("0","待支付");
        orderStautsMap.put("1","待接单");
        orderStautsMap.put("2","已接单");
        orderStautsMap.put("3","完成");
    }


    @Autowired
    private IOrderFinishService iOrderFinishService;

    @Autowired
    private IAddressService iAddressService;

    @Override
    public void saveAndUpdate(Publish publish) {
        LocalDateTime now = LocalDateTime.now();
        publish.setUpdateTime(now);
        // 更新接单员佣金 佣金=订单金额*0.8
        publish.setAmount(publish.getTip().multiply(tipRatio));
        if(publish.getId()==null){
            publish.setCreateTime(now);
            // 默认订单状态
            publish.setStauts("0");
            // 直接新增
            save(publish);
            return;
        }
        // 订单状态 = 0 才能更新
        Assert.isTrue("0".equals(publish.getStauts()) || "1".equals(publish.getStauts()) ,"此信息已被人接受，无法修改");
        updateById(publish);
    }

    /**
     * 获取我的发布列表
     * @param publish
     * @return
     */
    @Override
    public List<Publish> myPublishList(Publish publish) {
        LambdaQueryWrapper<Publish> queryWrapper = new LambdaQueryWrapper<>();
        if(publish.getPublisherId()!=null){
            queryWrapper.eq(Publish::getPublisherId, publish.getPublisherId());
        }
        List<Publish> list = list(queryWrapper);
        return list;
    }

    @Override
    public Page<PublishListVo> myPublishListPageNew(PublishDto publishDto, Page<Publish> page) {
        page = myPublishListPage(publishDto, page);
        // 组装一下
        List<Publish> records = page.getRecords();
        Page<PublishListVo> publishListVoPage = new Page<>(page.getPages(),page.getCurrent());
        List<PublishListVo> newRecords = new ArrayList<>();
        for (Publish publish : records) {
            PublishListVo publishListVo = new PublishListVo();
            publishListVo.setId(publish.getId());
            publishListVo.setServiceType(serverTypeMap.get(publish.getSceneType()));
            publish.setAcceptPhone(publish.getAcceptPhone());
            publishListVo.setCreateTime(publish.getCreateTime());
            // todo 待验证
            publishListVo.setTip(publish.getAmount());
            publishListVo.setFromAddress(publish.getFromAddress());
            publishListVo.setToAddress(publish.getToAddress());
            // 订单类型
            publishListVo.setStautsName(orderStautsMap.get(publish.getStauts()));
            publishListVo.setStauts(publish.getStauts());
            newRecords.add(publishListVo);
        }

        publishListVoPage.setRecords(newRecords);
        publishListVoPage.setTotal(page.getTotal());
        return publishListVoPage;
    }

    @Override
    public Page<Publish> myPublishListPage(PublishDto publishDto, Page<Publish> page) {
        LambdaQueryWrapper<Publish> queryWrapper = new LambdaQueryWrapper<>();

        // 接受状态
        if(StringUtils.isNotBlank(publishDto.getStauts())){
            queryWrapper.eq(Publish::getStauts,publishDto.getStauts());
        }
        // 接受人
        if (publishDto.getAcceptorId()!=null){
            queryWrapper.eq(Publish::getAssigneeId,publishDto.getAcceptorId());
        }
        // 场景
        if(StringUtils.isNotBlank(publishDto.getTypeId())){
            queryWrapper.eq(Publish::getSceneType,publishDto.getTypeId());
        }
        // 性别
        if(StringUtils.isNotBlank(publishDto.getSex())){
            List<String> sexList = new ArrayList<>();
            sexList.add("0");
            sexList.add(publishDto.getSex());
            queryWrapper.in(Publish::getSex,sexList);
        }
        // 我要接单-自己的订单不显示
        if(StringUtils.isNotBlank(publishDto.getIsAccept())){
            queryWrapper.ne(Publish::getPublisherId,publishDto.getPublisherId());
        }else{
            // 发布人
            if(publishDto.getPublisherId()!=null){
                queryWrapper.eq(Publish::getPublisherId,publishDto.getPublisherId());
            }
        }
        queryWrapper.orderByDesc(Publish::getId);
        page = page(page, queryWrapper);
        return page;
    }

    /**
     * 修改支付订单状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payStatus(PublishDto publishDto) {
        // 1.判断是否有此订单
        Publish publish = getById(publishDto.getOrderId());
        Assert.isTrue(publish!=null,"该订单不存在，请刷新后在试");
        // 2.判断操作人是不是和订单发布者是同一个人 最好是token里获取
        String errMsg = "";
        Boolean flag = false;
        Assert.isTrue(publishDto.getPublisherId().equals(publish.getPublisherId()),"只有发布者才能支付订单");
        if(OrderStauts.ORDERSTATUS_PUBLISHED.equals(publish.getStauts())){
            errMsg = "当前订单状态已支付，无需重复支付";
        } else if (OrderStauts.ORDERSTATUS_DONE.equals(publish.getStauts())){
            errMsg = "当前订单状态已完成，请刷新";
        }else if(OrderStauts.ORDERSTATUS_CANCELLED.equals(publish.getStauts())){
            errMsg = "当前订单状态已取消";
        }else{
            flag = true;
        }
        Assert.isTrue(flag,errMsg);

        LambdaUpdateWrapper<Publish> updateWrapper = getPublishLambdaUpdateWrapper(publishDto);
        update(updateWrapper);

    }

    /**
     * 更新订单的状态
     * @param publishDto
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOrderStatus(PublishDto publishDto) {

        // 1.判断是否有此订单
        Publish publish = getById(publishDto.getOrderId());
        Long assigneeId = publish.getAssigneeId();
        Assert.isTrue(publish!=null,"该订单不存在，请刷新后在试");
        // 2.判断操作人是不是和订单发布者是同一个人 最好是token里获取
        String errMsg = "";
        Boolean flag = false;
        Assert.isTrue(publishDto.getPublisherId().equals(publish.getPublisherId()),"只有发布者才能结束订单");
        if(OrderStauts.ORDERSTATUS_PUBLISHED.equals(publish.getStauts())){
           errMsg = "当前订单状态未接单，无法完成订单";
        } else if (OrderStauts.ORDERSTATUS_DONE.equals(publish.getStauts())){
            errMsg = "当前订单状态已完成，请刷新";
        }else if(OrderStauts.ORDERSTATUS_CANCELLED.equals(publish.getStauts())){
            errMsg = "当前订单状态已取消";
        }else{
            flag = true;
        }
        Assert.isTrue(flag,errMsg);

        LambdaUpdateWrapper<Publish> updateWrapper = getPublishLambdaUpdateWrapper(publishDto);
        update(updateWrapper);
        // 插入订单完成快照表
        OrderFinish orderFinish = new OrderFinish();
        orderFinish.setOrderId(publishDto.getOrderId());
        orderFinish.setPublisherId(publish.getPublisherId());
        orderFinish.setAcceptorComment("");
        orderFinish.setPublisherComment(publishDto.getPublisherComment());
        // 好评 默认5
        orderFinish.setPublisherRating(publishDto.getPublisherRating());
        orderFinish.setAcceptorRating(5);
        orderFinish.setFinishTime(LocalDateTime.now());
        orderFinish.setAcceptorId(assigneeId);
        orderFinish.setPublisher(publish.getPublisher());
        orderFinish.setAcceptor(publish.getAssigneer());
        orderFinish.setTotalAmount(publish.getTotalAmount());
        orderFinish.setTip(publish.getTip());
        orderFinish.setAmount(publish.getAmount());
        iOrderFinishService.save(orderFinish);
        // 根据接单人ID获取个人账户
        WxAccount wxAccount = iWxAccountService.getByUserId(assigneeId);

        // 接单完成后，根据订单金额在 account_details 中插入一条收入记录，并更新 accounts.balance。
        AccountDetails accountDetails = new AccountDetails();
        accountDetails.setAccountId(wxAccount.getId());
        accountDetails.setUserId(assigneeId);
        accountDetails.setOrderId(publishDto.getOrderId());
        accountDetails.setAmount(publish.getAmount());
        accountDetails.setType(OrderStauts.OPERATION_TYPE_IN);
        accountDetails.setCreateTime(LocalDateTime.now());
        accountDetails.setRemark("接单收入");
        iAccountDetailsService.save(accountDetails);
        // todo 更新账户余额
        wxAccount.setBalance(wxAccount.getBalance().add(publish.getAmount()));
        // 更新
        iWxAccountService.updateById(wxAccount);
    }

    private static @NotNull LambdaUpdateWrapper<Publish> getPublishLambdaUpdateWrapper(PublishDto publishDto) {
        Long orderId = publishDto.getOrderId();

        LambdaUpdateWrapper<Publish> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Publish::getId,orderId);
        // 订单状态
        updateWrapper.set(Publish::getStauts, publishDto.getStauts());
        // 更新时间
        updateWrapper.set(Publish::getUpdateTime,LocalDateTime.now());
        return updateWrapper;
    }

    /**
     * 取消订单的状态
     * @param publishDto
     */
    @Override
    public void cancel(PublishDto publishDto) {
        // 1.判断是否有此订单
        Publish publish = getById(publishDto.getOrderId());
        Assert.isTrue(publish!=null,"该订单不存在，请刷新后在试");
        // 2.判断操作人是不是和订单发布者是同一个人 最好是token里获取
        String errMsg = "";
        Boolean flag = false;
        Assert.isTrue(publishDto.getPublisherId().equals(publish.getPublisherId()),"只有发布者才能结束订单");
        // 判断订单是否可以取消(未接单可以取消）
        if(OrderStauts.ORDERSTATUS_PUBLISHED.equals(publish.getStauts())){
            flag = true;
        }else{
            errMsg = "当前订单已被接单，无法取消订单";
        }
        Assert.isTrue(flag,errMsg);
        LambdaUpdateWrapper<Publish> updateWrapper = getPublishLambdaUpdateWrapper(publishDto);
        update(updateWrapper);
    }

    @Override
    public void enterOrderStatus(PublishDto publishDto) {
        // 1.判断是否有此订单
        Publish publish = getById(publishDto.getOrderId());
        Assert.isTrue(publish!=null,"该订单不存在，请刷新后在试");
        // 2.判断操作人是不是和订单发布者是同一个人 最好是token里获取
        Assert.isTrue(publishDto.getAcceptorId().equals(publish.getAssigneeId()),"只有接单人才能确认订单");
       LambdaUpdateWrapper<Publish> updateWrapper = getPublishLambdaUpdateWrapper(publishDto);
        update(updateWrapper);
    }


}
