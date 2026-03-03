package org.zou.web.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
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
 * @since 2026-02-05
 */
@Data
@TableName("social.blog_articles")
public class BlogArticles implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 博客ID
     */
    @TableId
    private Long id;

    /**
     * 用户ID
     */
    private Long clientId;

    /**
     * 类别ID
     */
    private Integer categoryId;

    /**
     * 标题
     */
    private String title;

    /**
     * 展示图片
     */
    private String showcaseImage;



    /**
     * 文本内容
     */
    private String content;

    /**
     * 创建日期
     */
    private OffsetDateTime createdAt;

    /**
     * 更新日期
     */
    private OffsetDateTime updatedAt;


    /**
     * 点赞数量
     */

    private Integer likeCount;

    /**
     * 播放数量
     */

    private Integer viewCount;

    /**
     * 发布状态 0-待发布 1-发布
     */
    private String status;

    private String shareToken;





}
