package org.zou.web.controller;


import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.zou.dto.OrderDto;
import org.zou.dto.UserDto;
import org.zou.publish.domain.AjaxResult;
import org.zou.util.JwtUtil;
import org.zou.vo.VipOrderVo;
import org.zou.web.model.Orders;
import org.zou.web.service.IVipOrderService;
import org.zou.web.service.OrderService;

/**
 * <p>
 *  创建订单
 * </p>
 *
 * @author zou
 * @since 2026-02-10
 */
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class VipOrderController {
    @Autowired
    private IVipOrderService iVipOrderService;
    private final JwtUtil jwtUtil;

    @Autowired
    private OrderService orderService;

    /**
     * 创建订单
     */
    @PostMapping("/createOrder")
    public AjaxResult createOrder(@RequestBody OrderDto orderDto, HttpServletRequest request) throws Exception {
        UserDto user = jwtUtil.getUser(request);
//        VipOrder vipOrder = iVipOrderService.createVipOrder(orderDto, user.getId());
        Orders vipOrder = orderService.createVipOrder(orderDto, user.getId());
        return AjaxResult.success(vipOrder,"订单创建成功");
    }

    // 查询支付状态
    @PostMapping("/checkStatus")
    public AjaxResult checkStatus(@RequestBody OrderDto OrderDto ){
        Orders order = orderService.getOrderByOutTradeNo(OrderDto.getOrderNo());
        boolean flag = "1".equals(order.getStatus());
        if(flag){
            VipOrderVo vipOrderVo = new VipOrderVo();
            vipOrderVo.setOrderNo(order.getOrderNo());
            vipOrderVo.setPayType(order.getLevelId());
            return AjaxResult.success(vipOrderVo,"支付成功");
        }else{
            return AjaxResult.error("支付失败");
        }
    }
}
