package org.zou.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SmsLoginResponse {
    private String token;
    private Long userId;
    private String nickname;
    private String phone;
    private Integer payType;
}