package org.zou.dto;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 *
 * @TableName image
 */
@Data
@TableName(value = "bl_image",schema = "public")
public class Image implements Serializable {

    /**
     *
     */
    @NotNull(message = "图片id不能为空")
//    @Schema(description = "图片id")
    @TableId(type = IdType.AUTO)
    @JsonIgnore
    private Long id;

    @JsonIgnore
    @NotNull(message = "博客id不能为空")
//    @Schema(description = "博客id")
    @TableField("bl_id")
    private Long blogId;
    /**
     *
     */
    @NotBlank(message = "图片地址不能为空")
//    @Size(max = 255, message = "编码长度不能超过255")
//    @Schema(description = "图片地址")
    private String imgUrl;
    
    /**
     *
     */
//    @Schema(description = "图片大小")
    @TableField("img_size")
    private Integer imgSize;
    /**
     *
     */
    @JsonIgnore
//    @Schema(description = "创建时间")
    @TableField("create_at")
    private LocalDateTime createdAt;
    
    /**
     *
     */
    @JsonIgnore
//    @Schema(description = "更新时间")
    @TableField("update_at")
    private LocalDateTime updatedAt;

    /**
     *
     */
//    @Schema(description = "是否删除")
    @TableLogic
    private Boolean isDeleted;

}
