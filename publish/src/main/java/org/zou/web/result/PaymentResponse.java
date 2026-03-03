package org.zou.web.result;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Payment Response for API-based frontend integration
 * Provides structured response data for modern frontends
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {
    
    /**
     * Success status of the payment initiation
     */
    private boolean success;
    
    /**
     * Payment HTML content for rendering (for Alipay page pay)
     */
    private String paymentHtml;
    
    /**
     * Order number for tracking
     */
    private String orderNo;
    
    /**
     * Error message if any
     */
    private String errorMessage;
    
    /**
     * Error code if any
     */
    private String errorCode;
    
    /**
     * Success response builder with HTML
     */
    public static PaymentResponse successWithHtml(String paymentHtml, String orderNo) {
        return new PaymentResponse(true, paymentHtml, orderNo, null, null);
    }

    /**
     * Error response builder
     */
    public static PaymentResponse error(String errorMessage, String errorCode) {
        return new PaymentResponse(false, null, null, errorMessage, errorCode);
    }
}