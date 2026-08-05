package com.forum.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建评论 DTO
 */
@Data
public class CommentDTO {

    /**
     * 帖子 ID
     */
    @NotNull(message = "帖子 ID 不能为空")
    private Long postId;

    /**
     * 父评论 ID (0 表示一级评论)
     */
    private Long parentId;

    /**
     * 回复的评论 ID
     */
    private Long replyCommentId;

    @NotBlank(message = "评论内容不能为空")
    @Size(max = 2000, message = "评论内容长度不能超过 2000")
    private String content;
}
