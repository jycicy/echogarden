package com.echogarden.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class ArticleSaveRequest {

    @NotBlank(message = "文章标题不能为空")
    private String title;

    private String slug;

    private String summary;

    private String content;

    private String coverImage;

    private String channel;

    private List<String> tags;

    private Boolean isPublished;

    private Boolean isPinned;

    private Boolean clearNotionJson;
}
