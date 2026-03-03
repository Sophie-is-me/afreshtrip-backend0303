package org.zou.publish.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 *
 * </p>
 *
 * @author zou
 * @since 2025-10-18
 */
@TableName("account_details")
@Data
public class AccountDetails implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 账户余额明细ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 账户主表ID
     */
    private Long accountId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 明细金额
     */
    private BigDecimal amount;

    /**
     * 操作类型 1-入账 2-提现 3-扣回
     */
    private String type;

    /**
     * 操作时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 备注（如提现申请说明）
     */
    private String remark;

    /**
     * 订单ID
     */
    private Long orderId;
}
