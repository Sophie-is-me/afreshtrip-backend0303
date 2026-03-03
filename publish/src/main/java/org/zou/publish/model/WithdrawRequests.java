package org.zou.publish.model;

import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 体现记录表
 * </p>
 *
 * @author zou
 * @since 2025-10-18
 */
@TableName("withdraw_requests")
public class WithdrawRequests implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 提现申请ID
     */
    private Long id;

    /**
     * 接单员ID
     */
    private Long userId;

    /**
     * 提现金额
     */
    private BigDecimal amount;

    /**
     * 状态：0=待处理，1=已处理，2=拒绝
     */
    private String status;

    /**
     * 申请时间
     */
    private LocalDateTime createdTime;

    /**
     * 处理时间
     */
    private LocalDateTime processedTime;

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
    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
    }
    public LocalDateTime getProcessedTime() {
        return processedTime;
    }

    public void setProcessedTime(LocalDateTime processedTime) {
        this.processedTime = processedTime;
    }

    @Override
    public String toString() {
        return "WithdrawRequests{" +
            "id=" + id +
            ", userId=" + userId +
            ", amount=" + amount +
            ", status=" + status +
            ", createdTime=" + createdTime +
            ", processedTime=" + processedTime +
        "}";
    }
}
