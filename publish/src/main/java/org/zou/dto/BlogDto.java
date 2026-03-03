package org.zou.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class BlogDto {
//    @Schema(description = "标题")
//    @NotBlank(message = "标题不能为空")
    private String title;

//    @Schema(description = "文本内容")
//    @NotBlank(message = "文本内容不能为空")
    private String content;

//    @Schema(description = "摘要")
    private String excerpt;

//    @Schema(description = "标签")
    private List<String> tags;

//    @Schema(description = "分类ID")
    private Integer categoryId;

//    @Schema(description = "是否发布")
    private Boolean isPublished;

//    @Schema(description = "图片url")
    private List<String> imageUrl;

//    @Schema(description = "视频url")
    private List<String> videoUrl;

    // 封面url
    private String coverUrl;

    private Long blId;


    private Integer current;
    private Integer size;

    private Long userId;



}
