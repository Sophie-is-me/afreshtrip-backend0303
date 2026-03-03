package org.zou.web.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import lombok.extern.slf4j.Slf4j;
import org.zou.web.constant.OrderStauts;
import org.zou.web.model.Orders;
import org.zou.web.model.Subscriptions;
import org.zou.web.mapper.SubscriptionsMapper;
import org.zou.web.model.VipOrder;
import org.zou.web.service.ISubscriptionsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zou
 * @since 2026-02-11
 */
@Service
@Slf4j
public class SubscriptionsServiceImpl extends ServiceImpl<SubscriptionsMapper, Subscriptions> implements ISubscriptionsService {

    @Override
    public Subscriptions getSubscripByUserId(Long userId) {
        LambdaQueryWrapper<Subscriptions> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Subscriptions::getClientId,userId);
        return getOne(queryWrapper);
    }

    /**
     * 更新状态
     * @param vipOrder
     * @return
     */
    @Override
    public void updateSubscrip( Subscriptions oldSubscriptions,VipOrder vipOrder) {
        LambdaUpdateWrapper<Subscriptions> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(Subscriptions::getStatus,"1");
        updateWrapper.set(Subscriptions::getStartsAt,vipOrder.getStartTime());
        updateWrapper.set(Subscriptions::getExpiresAt,vipOrder.getEndTime());

        if(vipOrder.getPayType() > oldSubscriptions.getLevelId() ){
            // 等级 如果新订阅的等级大于原来的等级更新 否则不更新
            updateWrapper.set(Subscriptions::getLevelId,vipOrder.getPayType());
        }
        updateWrapper.eq(Subscriptions::getClientId,vipOrder.getUserId());
    }

    /**
     * 新增订阅
     */
    @Override
    public void insertSubscrip(VipOrder vipOrder){
//        Subscriptions subscriptions =   new Subscriptions();
//        subscriptions.setClientId(vipOrder.getUserId());
//        subscriptions.setLevelId(vipOrder.getPayType());
//        subscriptions.setStartsAt(vipOrder.getStartTime());
//        subscriptions.setExpiresAt(vipOrder.getEndTime());
//        save(subscriptions);
    }

    /**
     * 更新订阅状态
     * @param vipOrder
     * @return
     */
    @Override
    public void updateSubscrip(Subscriptions oldSubscriptions, Orders vipOrder) {
        LambdaUpdateWrapper<Subscriptions> updateWrapper = new LambdaUpdateWrapper<>();
        // 订单状态更新成已支付
        updateWrapper.set(Subscriptions::getStatus,"1");
        // 过期时间
//        updateWrapper.set(Subscriptions::getStartsAt,vipOrder.getStartsAt());
        updateWrapper.set(Subscriptions::getExpiresAt,vipOrder.getEndTime());
        log.info("oldLevel:{}" ,  oldSubscriptions.getLevelId() );
        log.info("newLevel:{}" ,  vipOrder.getLevelId() );
        if(vipOrder.getLevelId() > oldSubscriptions.getLevelId() ){
            // 等级 如果新订阅的等级大于原来的等级更新 否则不更新
            updateWrapper.set(Subscriptions::getLevelId,vipOrder.getLevelId());
        }
        updateWrapper.eq(Subscriptions::getClientId,vipOrder.getClientId());
        update(updateWrapper);
    }

    /**
     * 新增订阅
     */
    @Override
    public void insertSubscrip(Orders vipOrder){
        Subscriptions subscriptions =   new Subscriptions();
        subscriptions.setClientId(vipOrder.getClientId());
        subscriptions.setLevelId(vipOrder.getLevelId());
        subscriptions.setStartsAt(vipOrder.getStartsAt());
        subscriptions.setExpiresAt(vipOrder.getEndTime());
        subscriptions.setStatus(OrderStauts.ORDERSTATUS_PUBLISHED);
        subscriptions.setPrice(vipOrder.getAmount());
        save(subscriptions);
    }

    /**
     * 计算用户过期时间
     */
    @Override
    public OffsetDateTime calcExpires(Subscriptions subscriptions, Long durationDays){
        // 查询用户过期时间,计算新会员结束时间
        OffsetDateTime endTime = OffsetDateTime.now();
//        if(subscriptions != null){
//            // 不为空表示已经订阅过，获取过期时间
//            OffsetDateTime expiresAt = subscriptions.getExpiresAt();
//            // 从过期时间往后推迟
//            System.out.println("推迟天数:" + durationDays);
//            endTime = expiresAt.plusDays(durationDays);
//        }else{
//            // 如果是第一次则当天往后推迟天数
//            endTime = endTime.plusDays(durationDays);
//        }
        endTime = endTime.plusDays(durationDays);
        return endTime;
    }

    public static void main(String[] args) {
        OffsetDateTime endTime = OffsetDateTime.now();
        OffsetDateTime endTime1 = endTime.plusDays(30);
        System.out.println(endTime1);
    }
}
