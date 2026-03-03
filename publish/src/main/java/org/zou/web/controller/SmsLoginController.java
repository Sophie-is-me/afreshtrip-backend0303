package org.zou.web.controller;



import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.zou.dto.SmsLoginResponse;
import org.zou.dto.SmsSendRequest;
import org.zou.dto.SmsVerifyRequest;
import org.zou.publish.domain.AjaxResult;
import org.zou.web.service.SmsService;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/sms")
@RequiredArgsConstructor
//@ConditionalOnProperty(name = "aliyun.sms.endpoint")
/**
 * 验证码
 */
public class SmsLoginController {

//    @Resource
    private final SmsService smsService;

    /**
     * Send SMS verification code
     * 发送验证码
     */
    @PostMapping("/send-code")
//    @RateLimited
    public AjaxResult sendSmsCode(@RequestBody @Validated SmsSendRequest request) {
        try {
            // 发送验证码
            boolean sendResult = smsService.sendSms(request.getPhone());
            if (sendResult) {
                log.info("SMS code sent successfully to phone: {}", request.getPhone());
                return AjaxResult.success("验证码已发送，请检查手机", null);
            } else {
                log.warn("Failed to send SMS code to phone: {}", request.getPhone());
                return AjaxResult.error("发送验证码失败");
            }
        } catch (Exception e) {
            log.error("Error sending SMS code to phone: {}", request.getPhone(), e);
            return AjaxResult.error("发送验证码失败: " + e.getMessage());
        }
    }

    /**
     * Verify SMS code and login
     * 验证短信码，如成功并登录
     */
    @PostMapping("/verify-code")
//    @Operation(
//        summary = "Verify SMS code and login",
//        description = "Verifies the SMS code and returns a JWT token for authentication if successful."
//    )
    public AjaxResult verifySmsCode(@RequestBody @Validated SmsVerifyRequest request) {
        try {
            // 校验验证码
            Map<String, Object> result = smsService.checkSms(request.getPhone(), request.getCode());

            Boolean success = (Boolean) result.get("success");
            if (success != null && success) {
                SmsLoginResponse response = new SmsLoginResponse(
                    (String) result.get("token"),
                    ((Number) result.get("userId")).longValue(),
                    (String) result.get("nickname"),
                    (String) result.get("phone"),
                        Math.toIntExact((Long) result.get("payType"))
                );
                log.info("SMS login successful for phone: {}", request.getPhone());
                return AjaxResult.success(response,"登录成功");
            } else {
                String message = (String) result.get("message");
                log.warn("SMS verification failed for phone: {} - {}", request.getPhone(), message);
                return AjaxResult.error(message != null ? message : "验证码验证失败");
            }
        } catch (Exception e) {
            log.error("Error during SMS verification for phone: {}", request.getPhone(), e);
            return AjaxResult.error("登录失败: " + e.getMessage());
        }
    }
}
