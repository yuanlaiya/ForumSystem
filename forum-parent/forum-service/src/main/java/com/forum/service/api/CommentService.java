package com.forum.service.api;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.forum.model.dto.CommentDTO;
import com.forum.model.entity.Comment;

import java.util.List;

/**
 * 评论服务接口
 */
public interface CommentService {

    /**
     * 创建评论
     */
    Long createComment(CommentDTO commentDTO, Long userId);

    /**
     * 删除评论 (逻辑删除)
     */
    Boolean deleteComment(Long commentId, Long userId);

    /**
     * 获取帖子的评论列表
     */
    Page<Comment> getPostComments(Long postId, Integer pageNum, Integer pageSize);

    /**
     * 获取子评论 (回复)
     */
    List<Comment> getReplies(Long parentCommentId);

    /**
     * 点赞评论
     */
    Boolean likeComment(Long commentId, Long userId);

    /**
     * 取消点赞评论
     */
    Boolean unlikeComment(Long commentId, Long userId);

    /**
     * 审核评论 (管理员)
     */
    Boolean auditComment(Long commentId, Integer status);

    /**
     * 同步 Redis 评论计数到数据库
     */
    void syncRedisCountToDb();
}
