package org.zou.web.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

/**
 * <p>
 * 
 * </p>
 *
 * @author zou
 * @since 2026-02-06
 */
@Data
@TableName("social.comments")
public class Comment implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long articleId;

    private Long clientId;

    /**
     * 评论内容
     */
    private String commentContent;

    /**
     * 父ID
     */
    private Long parentId;

    /**
     * 回复评论id
     */
    @TableField(exist = false)
    private Long replyToCommentId;

    /**
     * 创建时间
     */
//    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @JsonFormat(
            pattern = "yyyy-MM-dd HH:mm:ss",       // 序列化输出的格式
            timezone = "GMT+8",                   // 时区（东八区）
            shape = JsonFormat.Shape.STRING   // 强制以字符串处理

    )
    private OffsetDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(exist = false)
    private LocalDateTime updatedAt;

    /**
     * 点赞数
     */
    private Integer likeCount;

    /**
     * 状态
     */
    private Boolean  isDeleted;


}
