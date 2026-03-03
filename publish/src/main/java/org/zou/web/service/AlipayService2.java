package org.zou.web.service;

/**
 * zbq 20260209
 * 支付服务
 */
public interface AlipayService2 {
    /**
     * 创建支付订单（生成支付链接/表单）
     * @param outTradeNo 商户订单号（唯一）
     * @param totalAmount 订单金额（单位：元，保留2位小数）
     * @param subject 订单标题
     * @param body 订单描述
     * @return 支付表单HTML（前端直接渲染即可唤起支付）
     */
    public String createPagePayOrder(String outTradeNo, String totalAmount, String subject, String body);


}
