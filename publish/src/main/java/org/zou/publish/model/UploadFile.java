package org.zou.publish.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 *
 * </p>
 *
 * @author zou
 * @since 2025-08-27
 */
@TableName("t_upload_file")
@Data
public class UploadFile implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.NONE)
    private Long id;

    /**
     * 文件名
     */
    private String fileName;

    /**
     * 扩展名
     */
    private String suffix;

    /**
     * 如 image/png
     */
    private String mediaType;

    /**
     * 文件大小
     */
    private Long fileSize;

    /**
     * 磁盘相对路径
     */
    private String filePath;

    /**
     * 上传时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;




}
