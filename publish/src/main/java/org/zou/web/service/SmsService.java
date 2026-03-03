package org.zou.web.service;

import java.util.Map;

public interface SmsService {
    boolean sendSms(String phone);
    Map<String, Object> checkSms(String phone, String code);
}
