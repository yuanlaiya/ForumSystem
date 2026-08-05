package com.forum.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建/更新帖子 DTO
 */
@Data
public class PostDTO {

    /**
     * 帖子 ID (更新时需要)
     */
    private Long id;

    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题长度不能超过 200")
    private String title;

    @NotBlank(message = "内容不能为空")
    @Size(max = 50000, message = "内容长度不能超过 50000")
    private String content;

    @NotNull(message = "分类 ID 不能为空")
    private Long categoryId;

    /**
     * 摘要 (可选，不填则自动生成)
     */
    private String summary;

    /**
     * 是否置顶 (0:否 1:是)
     */
    private Integer isTop;

    /**
     * 状态 (0:草稿 1:已发布)
     */
    @NotNull(message = "状态不能为空")
    private Integer status;
}
