package com.forum.service.api;

import com.forum.model.entity.Post;
import org.springframework.data.domain.Page;

/**
 * 帖子搜索服务接口 (Elasticsearch)
 */
public interface PostSearchService {

    /**
     * 索引帖子到 ES
     * @param post 帖子对象
     */
    void indexPost(Post post);

    /**
     * 从 ES 删除帖子索引
     * @param postId 帖子 ID
     */
    void deletePost(Long postId);

    /**
     * 搜索帖子
     * @param keyword 关键词
     * @param categoryId 分类 ID (可选)
     * @param page 页码
     * @param size 每页大小
     * @return 帖子列表
     */
    Page<Post> searchPosts(String keyword, Long categoryId, int page, int size);

    /**
     * 高亮搜索帖子
     * @param keyword 关键词
     * @param page 页码
     * @param size 每页大小
     * @return 带高亮的帖子列表
     */
    Page<Post> searchPostsHighlight(String keyword, int page, int size);
}
