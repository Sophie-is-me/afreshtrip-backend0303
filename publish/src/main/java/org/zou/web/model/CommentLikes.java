package org.zou.web.model;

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
 * @since 2026-02-11
 */
@TableName("social.comment_likes")
@Data
public class CommentLikes implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 点赞表ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long clientId;

    /**
     * 博客ID
     */
    private Long commentId;



    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

}
