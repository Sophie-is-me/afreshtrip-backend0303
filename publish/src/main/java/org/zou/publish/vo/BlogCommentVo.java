package org.zou.publish.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class BlogCommentVo implements Serializable {
    private static final long serialVersionUID = 1L;

//    @Schema(description = "博客id")
    private Long blId;

//    @Schema(description = "用户id")
    private Long userId;

//    @Schema(description = "标题")
    private String title;

//    @Schema(description = "摘要")
    private String excerpt;

//    @Schema(description = "文本内容")
    private String content;

//    @Schema(description = "标签")
    private List<String> tags;

//    @Schema(description = "分类")
    private String category;

//    @Schema(description = "是否发布")
    private Boolean isPublished;

//    @Schema(description = "slug")
    private String slug;

//    @Schema(description = "点赞量")

    private Integer like;

//    @Schema(description = "播放量")
    private Integer play;

//    @Schema(description = "图片url")
    private List<ImageUrlVo> imageUrl;

//    @Schema(description = "视频url")
    private List<VideoUrlVo> videoUrl;

//    @Schema(description = "创建时间")
    private String createdAt;

//    @Schema(description = "更新时间")
    private String updatedAt;

//    @Schema(description = "作者信息")
    private AuthorVo author;

//    @Schema(description = "评论")
    private List<CommentVo> comment;

    // 是否被点赞
    private String isLike;
}
