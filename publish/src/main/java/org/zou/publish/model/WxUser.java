package org.zou.publish.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 *
 * </p>
 *
 * @author zou
 * @since 2025-08-28
 */
@TableName("wx_user")
@Data
public class WxUser implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户ID主键
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 微信用户昵称
     */
    private String wxName;

    /**
     * 微信ID
     */
    private String wxId;

    /**
     * 1-男 2-女
     */
    private String sex;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 手机号码
     */
    private String phone;

    /**
     * 登录ip
     */
    private String loginIp;

    /**
     * 登录时间
     */
    private LocalDateTime loginDate;

    /**
     * 密码
     */
    private String password;

    /**
     *  默认地址ID
     */
    private Long defaultAddressId;

    /**
     * 接单员ID 默认=0 非接单员
     *
     */
    private Long applyId;


}
