package org.zou.web.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * <p>
 *  订单表
 * </p>
 *
 * @author zou
 * @since 2026-02-24
 */
@TableName("finance.orders")
@Data
public class Orders implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    // 用户ID
    private Long clientId;

    // 订阅等级
    private Long levelId;

    // 订单号
    private String orderNo;

    // 金额
    private BigDecimal amount;

    // 订单状态
    private String status;

    // 订单创建时间
    private OffsetDateTime created_at;

    @TableField(exist = false)
    private String payQrCode;


    @TableField(exist = false)
    private OffsetDateTime startsAt;

    @TableField(exist = false)
    private OffsetDateTime endTime;

    // 支付宝订单号
    @TableField(exist = false)
    private String AlipayTradeNo;
}
