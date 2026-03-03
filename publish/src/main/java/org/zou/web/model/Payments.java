package org.zou.web.model;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * <p>
 * 支付
 * </p>
 *
 * @author zou
 * @since 2026-02-24
 */
@TableName("finance.payments")
@Data
public class Payments implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    // 订单ID
    private Long orderId;

    // 用户ID
    private  Long clientId;

    // 订单金额
    private BigDecimal amount;


    //
    private String transactionId;


    // 支付方式 1-支付宝
    private String paymentMethod;

    // 支付连接
    private String paymentUrl;

    // 二维码url
    private String qrCodeUrl;

    // 状态
    private String status;
    // 创建时间
//    private OffsetDateTime created_at;

}
