package org.zou.publish.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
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
 * @since 2025-08-28
 */
@Data
@TableName("order_finish")
public class OrderFinish implements Serializable {

    private static final long serialVersionUID = 1L;
    @TableId(type= IdType.NONE)
    private Long id;

    /**
     * 发布订单ID
     */
    private Long orderId;

    /**
     * 发布人ID
     */
    private Long publisherId;

    /**
     * 接收人ID
     */
    private Long acceptorId;

    /**
     * 支出总额
     */
    private BigDecimal totalAmount;

    /**
     * 完成时间
     */
    private LocalDateTime finishTime;

    /**
     * 发布人评价
     */
    private String publisherComment;

    /**
     * 接单人评价
     */
    private String acceptorComment;

    /**
     * 发布人打分
     */
    private Integer publisherRating;

    /**
     * 接单人打分
     */
    private Integer acceptorRating;

    /**
     * 接单人昵称
     */
    private String acceptor;

    /**
     * 发布人昵称
     */
    private String publisher;

    /**
     * 本单金额
     */
    private BigDecimal amount;

    /**
     * 打赏金额
     */
    private BigDecimal tip;
}
