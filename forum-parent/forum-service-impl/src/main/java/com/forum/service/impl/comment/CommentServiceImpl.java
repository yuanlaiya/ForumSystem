package com.forum.service.impl.comment;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.forum.common.exception.BusinessException;
import com.forum.dao.mapper.CommentMapper;
import com.forum.model.dto.CommentDTO;
import com.forum.model.entity.Comment;
import com.forum.service.api.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;
    private final StringRedisTemplate redisTemplate;
    private final RabbitTemplate rabbitTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createComment(CommentDTO commentDTO, Long userId) {
        Comment comment = new Comment();
        comment.setPostId(commentDTO.getPostId());
        comment.setUserId(userId);
        comment.setParentId(commentDTO.getParentId());
        comment.setContent(commentDTO.getContent());
        comment.setLikeCount(0L);
        comment.setStatus(1);
        
        commentMapper.insert(comment);
        
        // 异步更新帖子评论数
        rabbitTemplate.convertAndSend("forum.comment.create", commentDTO.getPostId());
        
        return comment.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteComment(Long commentId, Long userId) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new BusinessException("评论不存在");
        }
        
        if (!comment.getUserId().equals(userId)) {
            throw new BusinessException("无权限删除此评论");
        }
        
        comment.setDeleted(true);
        return commentMapper.updateById(comment) > 0;
    }

    @Override
    public Page<Comment> getPostComments(Long postId, Integer pageNum, Integer pageSize) {
        Page<Comment> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getPostId, postId)
               .eq(Comment::getDeleted, false)
               .isNull(Comment::getParentId) // 只查询一级评论
               .orderByDesc(Comment::getCreateTime);
        
        return commentMapper.selectPage(page, wrapper);
    }

    @Override
    public List<Comment> getReplies(Long parentCommentId) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getParentId, parentCommentId)
               .eq(Comment::getDeleted, false)
               .orderByAsc(Comment::getCreateTime);
        
        return commentMapper.selectList(wrapper);
    }

    @Override
    public Boolean likeComment(Long commentId, Long userId) {
        String key = "comment:like:" + commentId;
        redisTemplate.opsForSet().add(key, userId.toString());
        redisTemplate.opsForValue().increment("comment:like:count:" + commentId);
        
        rabbitTemplate.convertAndSend("forum.comment.like", commentId);
        return true;
    }

    @Override
    public Boolean unlikeComment(Long commentId, Long userId) {
        String key = "comment:like:" + commentId;
        Long removed = redisTemplate.opsForSet().remove(key, userId.toString());
        
        if (removed != null && removed > 0) {
            redisTemplate.opsForValue().decrement("comment:like:count:" + commentId);
            return true;
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean auditComment(Long commentId, Integer status) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new BusinessException("评论不存在");
        }
        
        Comment update = new Comment();
        update.setId(commentId);
        update.setStatus(status);
        
        return commentMapper.updateById(update) > 0;
    }

    @Override
    public void syncRedisCountToDb() {
        // 定时任务同步 Redis 计数到数据库
    }
}
