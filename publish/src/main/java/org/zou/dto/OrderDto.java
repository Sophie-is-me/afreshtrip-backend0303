package org.zou.dto;

import lombok.Data;

@Data
public class OrderDto {
    // 支付订阅等级
    private String vipTypeCode;

    // 订单号
    private String orderNo;

    // 支付订阅等级ID
    private Long levelId;

}
