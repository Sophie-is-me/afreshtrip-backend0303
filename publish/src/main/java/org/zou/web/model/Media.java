package org.zou.web.model;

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
@TableName("social.media")
@Data
public class Media implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId
    private Long id;

    // 博客ID
    private Long articleId;

    // 类型 1-图片 2-视频
    private String mediaType;

    // url
    private String mediaUrl;

    // 说明
    private String caption;

    // 排序
    private Integer sortOrder;

    // 创建时间
    private OffsetDateTime createdAt;

    // 更新时间
    private OffsetDateTime updatedAt;

    // 删除
    private Boolean isDeleted;



}
