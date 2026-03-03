package org.zou.web.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.zou.dto.OrderDto;
import org.zou.web.model.Orders;
import org.zou.web.model.VipOrder;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zou
 * @since 2026-02-24
 */
public interface OrderService extends IService<Orders> {



    Orders createVipOrder(OrderDto orderDto, Long userId);

    Orders getOrderByOutTradeNo(String outTradeNo);

    boolean updateOrderStatus(Orders order);

}
