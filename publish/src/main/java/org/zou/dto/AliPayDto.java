package org.zou.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
//import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
//@Schema(description = "支付宝支付请求数据传输对象")
public class AliPayDto {
    
//    @Schema(description = "商户订单号，唯一标识一笔交易", example = "ORD123456789", required = true)
    @JsonProperty("out_trade_no")
    private String out_trade_no;
    
//    @Schema(description = "订单总金额，单位为元，精确到小数点后两位", example = "199.00", minimum = "0.01", maximum = "100000000")
    @JsonProperty("total_amount")
    private BigDecimal total_amount;
    
//    @Schema(description = "订单标题/商品名称，不能包含特殊字符如/,=,&等", example = "Premium Subscription", required = true)
    private String subject;
    
//    @Schema(description = "销售产品码，固定值FAST_INSTANT_TRADE_PAY（电脑网站支付）", example = "FAST_INSTANT_TRADE_PAY", hidden = true)
    @JsonProperty("product_code")
    private final String product_code = "FAST_INSTANT_TRADE_PAY";
}
