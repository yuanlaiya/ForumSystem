package com.forum.api.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.forum.common.result.Result;
import com.forum.model.dto.PostDTO;
import com.forum.model.vo.PostDetailVO;
import com.forum.model.vo.PostListItemVO;
import com.forum.service.api.PostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 帖子管理控制器
 */
@Tag(name = "帖子管理")
@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @Operation(summary = "发布帖子")
    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public Result<Long> createPost(@Valid @RequestBody PostDTO dto) {
        Long postId = postService.createPost(dto);
        return Result.success(postId);
    }

    @Operation(summary = "编辑帖子")
    @PutMapping("/{postId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public Result<Void> updatePost(@PathVariable Long postId, 
                                   @Valid @RequestBody PostDTO dto) {
        postService.updatePost(postId, dto);
        return Result.success();
    }

    @Operation(summary = "删除帖子 (逻辑删除)")
    @DeleteMapping("/{postId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public Result<Void> deletePost(@PathVariable Long postId) {
        postService.deletePost(postId);
        return Result.success();
    }

    @Operation(summary = "获取帖子详情")
    @GetMapping("/{postId}")
    public Result<PostDetailVO> getPostDetail(@PathVariable Long postId) {
        PostDetailVO vo = postService.getPostDetail(postId);
        return Result.success(vo);
    }

    @Operation(summary = "公开帖子列表 (无需登录)")
    @GetMapping("/public")
    public Result<Page<PostListItemVO>> getPublicPosts(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize,
            @RequestParam(required = false, defaultValue = "create_time") String sortBy,
            @RequestParam(required = false, defaultValue = "desc") String sortOrder) {
        Page<PostListItemVO> page = postService.getPublicPosts(categoryId, pageNum, pageSize, sortBy, sortOrder);
        return Result.success(page);
    }

    @Operation(summary = "我的帖子列表")
    @GetMapping("/my")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public Result<Page<PostListItemVO>> getMyPosts(
            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        Page<PostListItemVO> page = postService.getMyPosts(pageNum, pageSize);
        return Result.success(page);
    }

    @Operation(summary = "点赞帖子")
    @PostMapping("/{postId}/like")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public Result<Void> likePost(@PathVariable Long postId) {
        postService.likePost(postId);
        return Result.success();
    }

    @Operation(summary = "取消点赞")
    @DeleteMapping("/{postId}/like")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public Result<Void> unlikePost(@PathVariable Long postId) {
        postService.unlikePost(postId);
        return Result.success();
    }

    @Operation(summary = "增加浏览量")
    @PostMapping("/{postId}/view")
    public Result<Void> incrementView(@PathVariable Long postId) {
        postService.incrementView(postId);
        return Result.success();
    }

    @Operation(summary = "置顶帖子 (管理员)")
    @PutMapping("/{postId}/pin")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> pinPost(@PathVariable Long postId, 
                                @RequestParam Boolean isPinned) {
        postService.pinPost(postId, isPinned);
        return Result.success();
    }

    @Operation(summary = "加精帖子 (管理员)")
    @PutMapping("/{postId}/essence")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> setEssence(@PathVariable Long postId, 
                                   @RequestParam Boolean isEssence) {
        postService.setEssence(postId, isEssence);
        return Result.success();
    }

    @Operation(summary = "审核帖子 (管理员)")
    @PutMapping("/{postId}/audit")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> auditPost(@PathVariable Long postId, 
                                  @RequestParam Integer status) {
        postService.auditPost(postId, status);
        return Result.success();
    }
}
