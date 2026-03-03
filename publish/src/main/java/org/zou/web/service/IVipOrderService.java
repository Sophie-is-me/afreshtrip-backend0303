package org.zou.web.service;

import org.zou.allenum.VipTypeEnum;
import org.zou.dto.OrderDto;
import org.zou.web.model.VipOrder;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zou
 * @since 2026-02-10
 */
public interface IVipOrderService extends IService<VipOrder> {



    VipOrder createVipOrder(OrderDto orderDto, Long userId);

    VipOrder getOrderByOutTradeNo(String outTradeNo);

    boolean updateOrderStatus(VipOrder order);

}
