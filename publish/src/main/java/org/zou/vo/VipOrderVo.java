package org.zou.vo;

import lombok.Data;

@Data
public class VipOrderVo {
    // 支付类型
    private Long payType;
    // 订单号
    private String orderNo;
}
