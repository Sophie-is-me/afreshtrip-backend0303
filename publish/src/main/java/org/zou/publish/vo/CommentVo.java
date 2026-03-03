package org.zou.publish.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.OffsetDateTime;
import java.util.List;

@Data
public class CommentVo implements Serializable {
    private static final long serialVersionUID = 1L;

//    @Schema(description = "评论id")
    private Long id;

//    @Schema(description = "博客id")
    private Long blogId;

//    @Schema(description = "用户id")
    private Long userId;

//    @Schema(description = "内容")
    private String content;

//    @Schema(description = "回复评论id")
    private Long replyToCommentId;

//    @Schema(description = "创建时间")
    private String createdAt;

//    @Schema(description = "更新时间")
    private String updatedAt;

//    @Schema(description = "是否删除")
    private Boolean isDeleted;

//    @Schema(description = "作者信息")
    private AuthorVo author;

//    @Schema(description = "点赞数")
    private Integer likes;

//    @Schema(description = "是否已点赞")
    private Boolean isLiked;

//    @Schema(description = "回复列表")
    private List<CommentVo> replies;
}