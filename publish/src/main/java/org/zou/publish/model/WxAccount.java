package org.zou.publish.model;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 微信个人账户表
 * </p>
 *
 * @author zou
 * @since 2025-10-18
 */
@TableName("wx_account")
public class WxAccount implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 账户表id
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 账户ID（唯一）
     */
    private Long userId;

    /**
     * 账户余额
     */
    private BigDecimal balance;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public String toString() {
        return "WxAccount{" +
            "id=" + id +
            ", userId=" + userId +
            ", balance=" + balance +
            ", createTime=" + createTime +
            ", updateTime=" + updateTime +
        "}";
    }
}
