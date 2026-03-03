package org.zou.publish.model;

import cn.hutool.core.date.DatePattern;
import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 接单表
 * </p>
 *
 * @author zou
 * @since 2025-08-27
 */
@TableName("accept")
@Data
public class Accept implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 接单ID
     */
    @TableId(type = IdType.NONE)
    private Long id;

    /**
     * 发布人ID
     */
    private Long publisherId;

    /**
     * 订单id
     */
    private Long orderId;
    /**
     * 接单人ID，微信ID
     */
    private Long acceptorId;

    /**
     * 接单时间
     */
    @JsonFormat(pattern = DatePattern.NORM_DATETIME_PATTERN)
    private LocalDateTime createTime;

    /**
     * 接单人昵称，微信昵称
     */
    private String acceptorName;


}
