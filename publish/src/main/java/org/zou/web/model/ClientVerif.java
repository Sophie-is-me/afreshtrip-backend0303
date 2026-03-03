package org.zou.web.model;

import cn.hutool.core.date.DatePattern;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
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
 * @since 2026-02-10
 */
@TableName("users.client_verif")
@Data
public class ClientVerif implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId
    private Long id;

    private Long clientId;

    private String target;

    private String channel;

    private String veriCode;

    private Integer status;


    @JsonFormat(pattern = DatePattern.NORM_DATETIME_PATTERN)
    private OffsetDateTime createdAt;

    @JsonFormat(pattern = DatePattern.NORM_DATETIME_PATTERN)
    private OffsetDateTime  expiresAt;

    private Boolean isUsed;

    private String password;

}
