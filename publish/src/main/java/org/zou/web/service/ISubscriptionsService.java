package org.zou.web.service;

import org.zou.web.model.Orders;
import org.zou.web.model.Subscriptions;
import com.baomidou.mybatisplus.extension.service.IService;
import org.zou.web.model.VipOrder;

import java.time.OffsetDateTime;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zou
 * @since 2026-02-11
 */
public interface ISubscriptionsService extends IService<Subscriptions> {

    Subscriptions getSubscripByUserId(Long userId);

    void updateSubscrip( Subscriptions oldSubscriptions,VipOrder vipOrder);

    void insertSubscrip(VipOrder vipOrder);

    void updateSubscrip(Subscriptions oldSubscriptions, Orders vipOrder);

    void insertSubscrip(Orders vipOrder);

    OffsetDateTime calcExpires(Subscriptions subscriptions, Long durationDays);
}
