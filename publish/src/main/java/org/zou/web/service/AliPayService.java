package org.zou.web.service;


import jakarta.servlet.http.HttpServletResponse;
import org.zou.dto.AliPayDto;
import org.zou.web.result.PaymentResponse;

public interface AliPayService {
    // Traditional HTML redirect (for compatibility)
    String pay(AliPayDto aliPayDto, HttpServletResponse httpServletResponse) throws Exception;
    
    // Modern API approach - returns JSON for frontend integration
    PaymentResponse initiatePayment(AliPayDto aliPayDto) throws Exception;
}
