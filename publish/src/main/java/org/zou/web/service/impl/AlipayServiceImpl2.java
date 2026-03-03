package org.zou.web.service.impl;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.request.AlipayTradePagePayRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.zou.dto.AliPayDto;
import org.zou.web.service.AlipayService2;

import java.math.BigDecimal;

@Service
@Slf4j
public class AlipayServiceImpl2 implements AlipayService2 {



        private final AlipayClient alipayClient;

        @Value("${alipay.notifyUrl}")
        private String notifyUrl;

        @Value("${alipay.returnUrl}")
        private String returnUrl;

    private static final String CHARSET = "UTF-8";

    public AlipayServiceImpl2(AlipayClient alipayClient) {
            this.alipayClient = alipayClient;
        System.out.println();
    }

        /**
         * 创建支付订单（生成支付链接/表单）
         * @param outTradeNo 商户订单号（唯一）
         * @param totalAmount 订单金额（单位：元，保留2位小数）
         * @param subject 订单标题
         * @param body 订单描述
         * @return 支付表单HTML（前端直接渲染即可唤起支付）
         */
        @Override
        public String createPagePayOrder(String outTradeNo, String totalAmount, String subject, String body) {
            // 1. 创建支付请求对象
            AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
            // 设置异步通知地址
            request.setNotifyUrl(notifyUrl);
            // 设置同步跳转地址
            request.setReturnUrl(returnUrl);

            // 2. 组装请求参数（JSON格式）
            String bizContent = "{" +
                    "\"out_trade_no\":\"" + outTradeNo + "\"," +
                    "\"total_amount\":\"" + totalAmount + "\"," +
                    "\"subject\":\"" + subject + "\"," +
                    "\"body\":\"" + body + "\"," +
                    "\"product_code\":\"FAST_INSTANT_TRADE_PAY\"" +  // 电脑网站支付固定值
                    "}";
            request.setBizContent(bizContent);

            // 3. 调用支付宝接口生成支付表单
            try {
                // 执行请求，获取响应结果（HTML表单）
                return alipayClient.pageExecute(request).getBody();
            } catch (AlipayApiException e) {
                e.printStackTrace();
                throw new RuntimeException("创建支付订单失败：" + e.getErrMsg());
            }
    }



    /**
     * 参数验证
     */
    private void validatePaymentRequest(AliPayDto aliPayDto) {
        if (aliPayDto.getSubject() == null || aliPayDto.getSubject().trim().isEmpty()) {
            throw new IllegalArgumentException("订单标题不能为空");
        }
        if (aliPayDto.getTotal_amount() == null || aliPayDto.getTotal_amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("订单金额必须大于0");
        }
        if (aliPayDto.getOut_trade_no() == null || aliPayDto.getOut_trade_no().trim().isEmpty()) {
            throw new IllegalArgumentException("商户订单号不能为空");
        }

        // 验证金额格式（支付宝要求）
        String amountStr = aliPayDto.getTotal_amount().toString();
        if (amountStr.contains(".") && amountStr.split("\\.")[1].length() > 2) {
            throw new IllegalArgumentException("金额最多只能有两位小数");
        }
    }
}
