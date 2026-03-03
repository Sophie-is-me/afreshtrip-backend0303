package org.zou.web.model;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

/**
 * <p>
 * 
 * </p>
 *
 * @author zou
 * @since 2026-02-11
 */
@Data
@TableName("users.client_sub")
public class Subscriptions implements Serializable {

    private static final long serialVersionUID = 1L;
    @TableId
    private Long id;

    /**
     * 用户ID
     */
    private Long clientId;

    /**
     * 等级0-4 0为无订阅
     */
    private Long levelId;

    /**
     * 是否过期 active/expired
     */
    private String status;

    /**
     * 开始时间
     */
    private OffsetDateTime startsAt;

    /**
     * 过期时间
     */
    private OffsetDateTime expiresAt;

    private BigDecimal price;

}
