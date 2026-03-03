package org.zou.dto;

import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.util.Date;

@Data
public class UsersDto {
    @Size(max = 50, message = "昵称不能超过50")
//    @Schema(description = "昵称")
    private String nickname;
    /**
     *
     */
    @Size(max = 10, message = "编码长度不能超过10")
//    @Schema(description = "性别")
    @Length(max = 10, message = "编码长度不能超过10")
    private String gender;
    /**
     *
     */
//    @Schema(description = "出生日期")
    @Past(message = "出生日期必须是过去的日期")
    private Date birthDate;
    /**
     *
     */
    @Size(max = 20, message = "编码长度不能超过20")
//    @Schema(description = "电话")
    @Pattern(regexp = "^\\+?[0-9]{7,20}$", message = "电话格式不正确")
    private String phone;

//    @Schema(description = "头像")
    @Length(max = 255, message = "编码长度不能超过255")
    private String imageurl;

    private Long userId;

    // 邮件
    private String email;
}
