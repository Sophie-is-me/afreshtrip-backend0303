package org.zou.web.model;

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
 * @since 2026-02-05
 */
@Data

public class Blog implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 博客ID
     */
    @TableId
    private Long blId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 文本内容
     */
    private String content;

    /**
     * 创建日期
     */
    private LocalDateTime createdAt;

    /**
     * 更新日期
     */
    private LocalDateTime updatedAt;

    /**
     * 是否删除
     */
    private Boolean isDeleted;

    /**
     * 点赞数量
     */
    private Integer likeCount;

    /**
     * 播放数量
     */
    private Integer playCount;

    /**
     * 标题
     */
    private String title;

    /**
     * 摘要
     */
    private String excerpt;

    /**
     * 标签
     */
    private String tags;

    /**
     * 分类ID
     */
    private Integer categoryId;

    /**
     * 是否发布
     */
    private Boolean isPublished;

    /**
     * 封面图片url
     */
    private String coverUrl;



}
