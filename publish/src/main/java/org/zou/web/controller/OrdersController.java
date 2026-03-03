package org.zou.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.zou.dto.AliPayDto;
import org.zou.publish.domain.AjaxResult;
import org.zou.util.AlipayNotifyUtil;
import org.zou.web.model.Orders;
import org.zou.web.model.VipOrder;
import org.zou.web.service.AliPayService;
import org.zou.web.service.AlipayService2;
import org.zou.web.service.IVipOrderService;
import org.zou.web.service.OrderService;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/alipay")
public class OrdersController {


    @Autowired
    private AlipayNotifyUtil alipayNotifyUtil;

    @Autowired
    private OrderService orderService;

    /**
     * 支付结果异步通知（支付宝主动调用） zoubuqing2026
     * 注意：该接口需公网可访问，且返回格式必须是"success"或"fail"
     */
    @PostMapping("/notify")
    public String notify(HttpServletRequest request) {
        try {
            // 1. 验签（关键！防止伪造通知）
            // 支付宝SDK提供验签工具，此处简化，实际需调用验签方法
            boolean verifyResult = false; // 实际业务中替换为真实验签逻辑
            verifyResult = alipayNotifyUtil.verifyNotifySign(request);
            if (!verifyResult) {
                // 验签失败：直接返回fail，支付宝会重试（最多8次）
                System.err.println("支付宝回调验签失败，可能是伪造请求！");
                return "fail";
            }

            System.out.println("支付结果异步通知（支付宝主动调用）");
//            System.out.println(verifyResult);
            if (verifyResult) {
                // 2. 获取通知参数
                String outTradeNo = request.getParameter("out_trade_no"); // 商户订单号
                String tradeNo = request.getParameter("trade_no"); // 支付宝交易号
                String tradeStatus = request.getParameter("trade_status"); // 交易状态
                String totalAmount = request.getParameter("total_amount"); // 支付金额

                // 打印回调信息（方便对账）
                System.out.println("支付宝回调成功：");
                System.out.println("商城订单号：" + outTradeNo);
                System.out.println("支付宝交易号：" + tradeNo);
                System.out.println("支付状态：" + tradeStatus);
                System.out.println("支付金额：" + totalAmount);

                // 3. 第三步：根据支付状态修改订单
                if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                    // 1. 幂等性处理（防止支付宝重复回调）：先查订单状态，已付款则直接返回success
                    Orders order = orderService.getOrderByOutTradeNo(outTradeNo);
                    if (order == null) {
                        System.err.println("回调订单不存在：" + outTradeNo);
                        return "fail";
                    }
                    if ("1".equals(order.getStatus())) { // 已付款
                        return "success";
                    }

                    // 2. 修改订单状态（已付款）+ 记录支付宝交易号 + 更新付款时间
                    Orders vipOrder = new Orders();
                    // 支付金额
                    vipOrder.setAmount(new BigDecimal(totalAmount));
                    // 订单号
                    vipOrder.setOrderNo(outTradeNo);
                    // 支付宝订单号
                    vipOrder.setAlipayTradeNo(tradeNo);
                    boolean updateSuccess = orderService.updateOrderStatus(vipOrder);
                    if (updateSuccess) {
                        // 可选：触发后续业务（发货、扣库存、发通知等）
//                        iVipOrderService.doAfterPaySuccess(outTradeNo);
                        return "success"; // 必须返回success，支付宝停止重试
                    } else {
                        System.err.println("订单状态修改失败：" + outTradeNo);
                        return "fail";
                    }
                }

            } else {
                return "fail";
            }

        } catch (Exception e) {
            e.printStackTrace();
            return "fail";
        }
        return "success";
    }

    /**
     * 支付成功同步跳转（前端页面）
     */
    @GetMapping("/return")
    public Map<String, String> returnPage(HttpServletRequest request) {
        Map<String, String> result = new HashMap<>();
        result.put("code", "200");
        result.put("msg", "支付成功");
        result.put("outTradeNo", request.getParameter("out_trade_no"));
        return result;
    }

    /**
     * 更新订单测试
     */
    @GetMapping("/updateOrderStatus")
    public AjaxResult updateOrderStatus() throws Exception {
        Orders order = new Orders();
        order.setStatus("1");
        order.setOrderNo("ORD2026021110120700037685");
        order.setAmount(new BigDecimal("39.00"));
        order.setAlipayTradeNo("alipaytest001");
        boolean updateSuccess = orderService.updateOrderStatus(order);

        return AjaxResult.success("success");
    }



}
