package org.zou.dto;

import lombok.Data;

@Data
public class UserDto {
    private String wxName;
    private String password;
    private String sex;
    private String phone;

    /**
     *  默认地址ID
     */
    private Long defaultAddressId;

    /**
     * 接单员ID 默认=0 非接单员
     *
     */
    private String applyId;

    /**
     * 本系统用户ID
     */
    private Long id;

    /**
     * 微信ID
     */
    private String wxId;

    /**
     * token
     */
    private String token;
}
