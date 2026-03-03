package org.zou.dto;

import lombok.Data;

@Data
public class LikeBlogDto {
    private Long blId;

    // 1-点赞 0-取消点赞
    private String type;

    private Long userId;

    // 评论id
    private Long commentId;
}
