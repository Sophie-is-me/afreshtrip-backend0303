package org.zou.web.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

/**
 * <p>
 * 
 * </p>
 *
 * @author zou
 * @since 2026-02-05
 */
@Data
@TableName("users.client_acc")
public class Users implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId
    private Long id;

    private String nickname;

    private String gender;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDate birthDate;

    private String phone;

    private String password;

    private String email;

    private String role;

    private OffsetDateTime createdAt;



    private Boolean isDeleted;

    private String imageUrl;

    /**
     * Timestamp of last successful login
     */
//    @Schema(description = "最后登录时间")
    private OffsetDateTime lastLoginAt;

    /**
     * Account status - false means account is disabled
     */
//    @Schema(description = "账户状态")
    @TableField(exist = false)
    private Boolean isActive;
    /**
     * SMS verification code for phone login
     */
//    @Schema(description = "短信验证码")
    @TableField(exist = false)
    private String smsCode;

    /**
     * Expiry time for SMS verification code
     */
//    @Schema(description = "短信验证码过期时间")
    @TableField(exist = false)
    private OffsetDateTime smsCodeExpiry;

    /**
     * Email verification code for email login
     */
//    @Schema(description = "邮箱验证码")
    @TableField(exist = false)
    private String emailCode;

    /**
     * Expiry time for email verification code
     */
//    @Schema(description = "邮箱验证码过期时间")
    @TableField(exist = false)
    private OffsetDateTime emailCodeExpiry;

    @TableField(exist = false)
    private Long payType;

    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private OffsetDateTime startTime;

    @TableField(exist = false)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private OffsetDateTime endTime;


}
