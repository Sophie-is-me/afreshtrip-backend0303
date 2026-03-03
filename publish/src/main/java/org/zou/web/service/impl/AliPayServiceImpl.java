package org.zou.web.service.impl;

import com.alibaba.fastjson.JSON;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.request.AlipayTradePagePayRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.zou.config.AliPayConfig;
import org.zou.dto.AliPayDto;
import org.zou.web.result.PaymentResponse;
import org.zou.web.service.AliPayService;

import java.math.BigDecimal;

@Service
@Slf4j
public class AliPayServiceImpl implements AliPayService {
    private static final String FORMAT = "json";
    private static final String CHARSET = "UTF-8";
    private static final String SIGN_TYPE = "RSA2";
    
    @Autowired
    private AliPayConfig aliPayConfig;
    
    @Autowired
    private AliPayRetryService retryService;

    @Override
    public String pay(AliPayDto aliPayDto, HttpServletResponse httpServletResponse) throws Exception{
        String orderNo = aliPayDto.getOut_trade_no();
        log.info("开始处理支付宝支付请求，订单号: {}", orderNo);
        
        try {
            // 1. 参数验证（符合文档要求）
            validatePaymentRequest(aliPayDto);

            // 2. 执行支付请求（带重试机制）
            String result = retryService.executeWithRetry(
                () -> executePaymentRequest(aliPayDto),
                "Alipay payment request"
            );

            log.info("响应输出{}",result);

            // 3. 输出响应
//            httpServletResponse.setContentType("text/html;charset=" + CHARSET);
//            httpServletResponse.getWriter().write(result);
//            httpServletResponse.getWriter().flush();
//            httpServletResponse.getWriter().close();
            
            log.info("支付宝支付请求处理成功，订单号: {}", orderNo);
            return result;
            
        } catch (RuntimeException e) {
            log.error("处理支付宝支付请求时发生错误，订单号: {}, 错误信息: {}", orderNo, e.getMessage(), e);
            throw new RuntimeException("支付请求处理失败: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("处理支付宝支付请求时发生未知错误，订单号: {}, 错误信息: {}", orderNo, e.getMessage(), e);
            throw new RuntimeException("支付请求处理失败: " + e.getMessage(), e);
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
    
    /**
     * 执行支付请求
     */
    private String executePaymentRequest(AliPayDto aliPayDto) throws AlipayApiException {
        // 创建alipay客户端
        AlipayClient alipayClient = new DefaultAlipayClient(
                aliPayConfig.getGatewayUrl(),
                aliPayConfig.getAppId(),
                aliPayConfig.getPrivateKey(),
                FORMAT,
                CHARSET,
                aliPayConfig.getAlipayPublicKey(),
                SIGN_TYPE
        );

        // 创建请求参数对象
        AlipayTradePagePayRequest alipayTradePagePayRequest = new AlipayTradePagePayRequest();
        alipayTradePagePayRequest.setReturnUrl(aliPayConfig.getReturnUrl()); // 跳转地址
        alipayTradePagePayRequest.setNotifyUrl(aliPayConfig.getNotifyUrl()); // 回调地址
        alipayTradePagePayRequest.setBizContent(JSON.toJSONString(aliPayDto)); // 参数

        // 执行请求
        var response = alipayClient.pageExecute(alipayTradePagePayRequest);

        // 记录支付宝接口返回的原始信息
        log.info("支付宝接口原始响应 - 订单号: {}, 响应码: {}, 响应消息: {}, 子响应码: {}, 子响应消息: {}, 响应体长度: {}",
                aliPayDto.getOut_trade_no(), response.getCode(), response.getMsg(),
                response.getSubCode(), response.getSubMsg(),
                response.getBody() != null ? response.getBody().length() : 0);

        // 记录响应体前500个字符，避免日志过长
        String bodyPreview = response.getBody();
        
        log.info("支付宝接口响应体预览: {}", bodyPreview);

        return response.getBody();
    }

    @Override
    public PaymentResponse initiatePayment(AliPayDto aliPayDto) throws Exception {
        String orderNo = aliPayDto.getOut_trade_no();
        log.info("Now Initiating payment API request for order: {}", orderNo);

        try {
            // 参数验证
            validatePaymentRequest(aliPayDto);

            // 生成支付HTML
            String paymentHtml = retryService.executeWithRetry(
                () -> executePaymentRequest(aliPayDto),
                "Alipay payment request"
            );

            log.info("Payment initiation successful for order: {}", orderNo);
            return PaymentResponse.successWithHtml(paymentHtml, orderNo);

        } catch (Exception e) {
            log.error("Payment initiation failed for order: {}, error: {}", orderNo, e.getMessage(), e);
            return PaymentResponse.error("Payment initiation failed: " + e.getMessage(), "PAYMENT_ERROR");
        }
    }


}
