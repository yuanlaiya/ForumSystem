package com.forum.job;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * 定时任务：同步 Redis 计数到数据库
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CountSyncJob {

    private final StringRedisTemplate redisTemplate;
    // private final PostMapper postMapper;
    // private final CommentMapper commentMapper;

    private static final String POST_VIEW_COUNT_PREFIX = "post:view:";
    private static final String POST_LIKE_COUNT_PREFIX = "post:like:";

    /**
     * 每 5 分钟同步一次浏览量
     */
    @Scheduled(fixedRate = 300000)
    public void syncPostViewCount() {
        log.info("开始同步帖子浏览量...");
        
        try {
            Set<String> keys = redisTemplate.keys(POST_VIEW_COUNT_PREFIX + "*");
            if (keys == null || keys.isEmpty()) {
                return;
            }

            for (String key : keys) {
                String viewCountStr = redisTemplate.opsForValue().get(key);
                if (viewCountStr != null) {
                    Long postId = Long.parseLong(key.replace(POST_VIEW_COUNT_PREFIX, ""));
                    Long viewCount = Long.parseLong(viewCountStr);
                    
                    // TODO: 更新数据库
                    // postMapper.updateViewCount(postId, viewCount);
                    
                    log.info("同步帖子浏览量，postId: {}, viewCount: {}", postId, viewCount);
                }
            }
            
            log.info("帖子浏览量同步完成");
        } catch (Exception e) {
            log.error("同步帖子浏览量失败", e);
        }
    }

    /**
     * 每 10 分钟同步一次点赞数
     */
    @Scheduled(fixedRate = 600000)
    public void syncPostLikeCount() {
        log.info("开始同步帖子点赞数...");
        
        try {
            Set<String> keys = redisTemplate.keys(POST_LIKE_COUNT_PREFIX + "*");
            if (keys == null || keys.isEmpty()) {
                return;
            }

            for (String key : keys) {
                String likeCountStr = redisTemplate.opsForValue().get(key);
                if (likeCountStr != null) {
                    Long postId = Long.parseLong(key.replace(POST_LIKE_COUNT_PREFIX, ""));
                    Long likeCount = Long.parseLong(likeCountStr);
                    
                    // TODO: 更新数据库
                    // postMapper.updateLikeCount(postId, likeCount);
                    
                    log.info("同步帖子点赞数，postId: {}, likeCount: {}", postId, likeCount);
                }
            }
            
            log.info("帖子点赞数同步完成");
        } catch (Exception e) {
            log.error("同步帖子点赞数失败", e);
        }
    }
}
