package org.zou.web.service;

import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@ConditionalOnProperty(name = "aliyun.sms.endpoint")
public class ComSmsService {
    @Resource
    private Client client;

    public boolean send(String phone, String code) {
        SendSmsRequest request = new SendSmsRequest()
                .setPhoneNumbers(phone)
                .setSignName("安思达乐天津信息科技")
                .setTemplateCode("SMS_277375935")
                .setTemplateParam("{\"code\":\"" + code + "\"}");
        try {
            SendSmsResponse response = client.sendSms(request);//发送短信

            String resultCode = response.getBody().getCode();//获取响应体，获取响应状态码

            if ("OK".equals(resultCode)) {
                return true; // 发送成功
            } else {
                log.error("短信发送失败，手机号：{}，原因：{}", phone, response.getBody().getMessage());
                return false;
            }
        } catch (Exception e) {
            log.error("短信发送异常，手机号：{}，错误：{}", phone, e.getMessage(), e);
            return false;
        }
    }
}