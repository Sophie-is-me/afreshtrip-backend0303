package org.zou.web.model;

import com.baomidou.mybatisplus.annotation.TableName;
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
 * @since 2026-02-11
 */
@TableName("social.likes_article")
@Data
public class BlogLikes implements Serializable {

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
    private Long articleId;



    /**
     * 创建时间
     */
    private OffsetDateTime createdAt;

}
