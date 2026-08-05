package com.forum.api.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.forum.common.result.Result;
import com.forum.model.dto.CommentDTO;
import com.forum.model.entity.Comment;
import com.forum.service.api.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 评论管理控制器
 */
@Tag(name = "评论管理")
@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @Operation(summary = "发布评论")
    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public Result<Long> createComment(@Valid @RequestBody CommentDTO dto) {
        Long commentId = commentService.createComment(dto);
        return Result.success(commentId);
    }

    @Operation(summary = "编辑评论")
    @PutMapping("/{commentId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public Result<Void> updateComment(@PathVariable Long commentId,
                                      @Valid @RequestBody CommentDTO dto) {
        commentService.updateComment(commentId, dto);
        return Result.success();
    }

    @Operation(summary = "删除评论 (逻辑删除)")
    @DeleteMapping("/{commentId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public Result<Void> deleteComment(@PathVariable Long commentId) {
        commentService.deleteComment(commentId);
        return Result.success();
    }

    @Operation(summary = "获取帖子的评论列表")
    @GetMapping("/post/{postId}")
    public Result<List<Comment>> getPostComments(@PathVariable Long postId,
                                                  @RequestParam(required = false, defaultValue = "1") Integer pageNum,
                                                  @RequestParam(required = false, defaultValue = "20") Integer pageSize) {
        Page<Comment> page = commentService.getPostComments(postId, pageNum, pageSize);
        return Result.success(page.getRecords());
    }

    @Operation(summary = "获取回复列表")
    @GetMapping("/replies/{parentId}")
    public Result<List<Comment>> getReplies(@PathVariable Long parentId) {
        List<Comment> replies = commentService.getReplies(parentId);
        return Result.success(replies);
    }

    @Operation(summary = "点赞评论")
    @PostMapping("/{commentId}/like")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public Result<Void> likeComment(@PathVariable Long commentId) {
        commentService.likeComment(commentId);
        return Result.success();
    }

    @Operation(summary = "取消点赞评论")
    @DeleteMapping("/{commentId}/like")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public Result<Void> unlikeComment(@PathVariable Long commentId) {
        commentService.unlikeComment(commentId);
        return Result.success();
    }

    @Operation(summary = "审核评论 (管理员)")
    @PutMapping("/{commentId}/audit")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> auditComment(@PathVariable Long commentId,
                                     @RequestParam Integer status) {
        commentService.auditComment(commentId, status);
        return Result.success();
    }

    @Operation(summary = "我的评论列表")
    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public Result<Page<Comment>> getMyComments(
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        Page<Comment> page = commentService.getMyComments(pageNum, pageSize);
        return Result.success(page);
    }
}
