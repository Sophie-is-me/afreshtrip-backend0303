package org.zou.dto;

import lombok.Data;

@Data
public class CommentDto {
    /**
     * 博客ID
     */
    private Long  blId;

    /**
     *  回复评论id
     */
    private Long replyToCommentId;

    /**
     *  评论内容
     */
    private String content;

    /**
     * 用户ID
     */
    private Long userId;
}
