package com.forum.mq.consumer.post;

import com.forum.dao.mapper.PostMapper;
import com.forum.model.entity.Post;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 帖子消息消费者
 * 处理帖子创建后的异步任务：ES 索引、通知等
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PostMessageConsumer {

    private final PostMapper postMapper;
    // private final PostSearchService postSearchService; // ES 服务

    /**
     * 监听帖子创建消息
     */
    @RabbitListener(bindings = @QueueBinding(
        value = @Queue(value = "forum.post.create.queue", durable = "true"),
        exchange = @Exchange(value = "forum.post.exchange", type = "topic"),
        key = "forum.post.create"
    ))
    public void handlePostCreate(Long postId) {
        try {
            log.info("收到帖子创建消息，postId: {}", postId);
            
            // 查询帖子详情
            Post post = postMapper.selectById(postId);
            if (post == null) {
                log.error("帖子不存在，postId: {}", postId);
                return;
            }
            
            // TODO: 同步到 Elasticsearch
            // postSearchService.indexPost(post);
            
            // TODO: 发送通知给关注者
            
            log.info("帖子创建异步处理完成，postId: {}", postId);
        } catch (Exception e) {
            log.error("处理帖子创建消息失败，postId: {}", postId, e);
            // 可以添加重试逻辑或放入死信队列
        }
    }

    /**
     * 监听帖子删除消息
     */
    @RabbitListener(bindings = @QueueBinding(
        value = @Queue(value = "forum.post.delete.queue", durable = "true"),
        exchange = @Exchange(value = "forum.post.exchange", type = "topic"),
        key = "forum.post.delete"
    ))
    public void handlePostDelete(Long postId) {
        try {
            log.info("收到帖子删除消息，postId: {}", postId);
            
            // TODO: 从 Elasticsearch 删除
            // postSearchService.deletePost(postId);
            
            log.info("帖子删除异步处理完成，postId: {}", postId);
        } catch (Exception e) {
            log.error("处理帖子删除消息失败，postId: {}", postId, e);
        }
    }
}
