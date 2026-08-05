package com.forum.service.api;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.forum.model.dto.CommentDTO;
import com.forum.model.dto.PostDTO;
import com.forum.model.vo.PostDetailVO;
import com.forum.model.vo.PostListItemVO;

import java.util.List;

/**
 * 帖子服务接口
 */
public interface PostService {

    /**
     * 创建帖子
     */
    Long createPost(PostDTO postDTO, Long userId);

    /**
     * 更新帖子
     */
    Boolean updatePost(PostDTO postDTO, Long userId);

    /**
     * 删除帖子 (逻辑删除)
     */
    Boolean deletePost(Long postId, Long userId);

    /**
     * 获取帖子详情
     */
    PostDetailVO getPostDetail(Long postId, Long currentUserId);

    /**
     * 分页查询帖子列表
     */
    Page<PostListItemVO> getPostPage(Integer pageNum, Integer pageSize, Long categoryId, String keyword, String sortBy);

    /**
     * 获取用户发布的帖子
     */
    Page<PostListItemVO> getUserPosts(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 增加浏览量 (异步/Redis 方式)
     */
    void incrementViewCount(Long postId);

    /**
     * 点赞帖子
     */
    Boolean likePost(Long postId, Long userId);

    /**
     * 取消点赞帖子
     */
    Boolean unlikePost(Long postId, Long userId);

    /**
     * 置顶/取消置顶帖子 (管理员)
     */
    Boolean toggleTop(Long postId, Boolean isTop);

    /**
     * 加精/取消精华帖子 (管理员)
     */
    Boolean toggleEssence(Long postId, Boolean isEssence);

    /**
     * 审核帖子 (管理员)
     */
    Boolean auditPost(Long postId, Integer status);

    /**
     * 批量同步 Redis 计数到数据库 (定时任务)
     */
    void syncRedisCountToDb();

    /**
     * 搜索帖子 (ES)
     */
    List<PostListItemVO> searchPosts(String keyword, Integer pageNum, Integer pageSize);
}
