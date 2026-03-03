package org.zou.dto;

//import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Unified payment response DTO
 * Returns consistent response format for all payment methods
 */
@Data
//@Schema(description = "统一支付响应")
public class UnifiedPaymentResponse {
    
    /**
     * 是否成功
     */
//    @Schema(description = "是否成功", example = "true")
    private boolean success;
    
    /**
     * 订单号
     */
//    @Schema(description = "订单号", example = "ORD123456789")
    private String orderNo;
    
    /**
     * 支付方式
     */
//    @Schema(description = "支付方式", example = "ALIPAY")
    private String paymentMethod;
    
    /**
     * 支付HTML内容（Alipay）
     */
//    @Schema(description = "支付HTML内容（仅Alipay返回）")
    private String paymentHtml;
    
    /**
     * Stripe客户端密钥
     */
//    @Schema(description = "Stripe客户端密钥（仅Stripe返回）")
    private String clientSecret;
    
    /**
     * 错误消息
     */
//    @Schema(description = "错误消息")
    private String errorMessage;
    
    /**
     * 错误代码
     */
//    @Schema(description = "错误代码")
    private String errorCode;
    
    /**
     * 创建成功响应
     */
    public static UnifiedPaymentResponse success(String orderNo, String paymentMethod, String paymentHtml, String clientSecret) {
        UnifiedPaymentResponse response = new UnifiedPaymentResponse();
        response.setSuccess(true);
        response.setOrderNo(orderNo);
        response.setPaymentMethod(paymentMethod);
        response.setPaymentHtml(paymentHtml);
        response.setClientSecret(clientSecret);
        return response;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public void setPaymentHtml(String paymentHtml) {
        this.paymentHtml = paymentHtml;
    }

    public void setClientSecret(String clientSecret) {
        this.clientSecret = clientSecret;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    /**
     * 创建错误响应
     */
    public static UnifiedPaymentResponse error(String errorMessage, String errorCode) {
        UnifiedPaymentResponse response = new UnifiedPaymentResponse();
        response.setSuccess(false);
        response.setErrorMessage(errorMessage);
        response.setErrorCode(errorCode);
        return response;
    }
}