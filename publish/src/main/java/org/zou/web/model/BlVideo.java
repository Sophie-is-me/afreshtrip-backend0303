package org.zou.web.model;

import com.baomidou.mybatisplus.annotation.TableName;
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
@TableName("bl_video")
public class BlVideo implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long viId;

    private Long blogId;

    private String viUrl;

    private LocalDateTime createdAt;

    public Long getViId() {
        return viId;
    }

    public void setViId(Long viId) {
        this.viId = viId;
    }
    public Long getBlogId() {
        return blogId;
    }

    public void setBlogId(Long blogId) {
        this.blogId = blogId;
    }
    public String getViUrl() {
        return viUrl;
    }

    public void setViUrl(String viUrl) {
        this.viUrl = viUrl;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "BlVideo{" +
            "viId=" + viId +
            ", blogId=" + blogId +
            ", viUrl=" + viUrl +
            ", createdAt=" + createdAt +
        "}";
    }
}
