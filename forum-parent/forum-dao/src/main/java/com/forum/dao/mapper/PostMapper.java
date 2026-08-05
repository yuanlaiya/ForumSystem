package com.forum.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.forum.model.entity.Post;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 帖子 Mapper 接口
 */
@Mapper
public interface PostMapper extends BaseMapper<Post> {

    /**
     * 增加浏览量 (使用数据库原子操作，避免并发问题)
     */
    int incrementViewCount(@Param("postId") Long postId);

    /**
     * 增加点赞数
     */
    int incrementLikeCount(@Param("postId") Long postId);

    /**
     * 减少点赞数
     */
    int decrementLikeCount(@Param("postId") Long postId);

    /**
     * 增加评论数
     */
    int incrementCommentCount(@Param("postId") Long postId);

    /**
     * 减少评论数
     */
    int decrementCommentCount(@Param("postId") Long postId);
}
