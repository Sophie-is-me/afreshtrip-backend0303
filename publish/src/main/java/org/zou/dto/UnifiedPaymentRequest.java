package org.zou.dto;


import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.zou.allenum.VipTypeEnum;

/**
 * Unified payment request DTO
 * Frontend only needs to specify VIP type and payment method
 */
@Data
//@Schema(description = "统一支付请求")
public class UnifiedPaymentRequest {
    
    /**
     * VIP会员类型
     */
    @NotNull(message = "VIP类型不能为空")
//    @Schema(description = "VIP会员类型", required = true, example = "VIP_MONTH")
    private VipTypeEnum vipType;
    
    /**
     * 支付方式
     */
    @NotNull(message = "支付方式不能为空")
//    @Schema(description = "支付方式", required = true, example = "ALIPAY", allowableValues = {"ALIPAY", "STRIPE"})
    private PaymentMethod paymentMethod;
    
    public enum PaymentMethod {
        ALIPAY, STRIPE
    }
}