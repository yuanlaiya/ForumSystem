package com.forum.service.impl.post;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.forum.common.exception.BusinessException;
import com.forum.dao.mapper.PostMapper;
import com.forum.dao.mapper.PostContentMapper;
import com.forum.model.dto.PostDTO;
import com.forum.model.entity.Post;
import com.forum.model.entity.PostContent;
import com.forum.model.vo.PostDetailVO;
import com.forum.model.vo.PostListItemVO;
import com.forum.service.api.PostSearchService;
import com.forum.service.api.PostService;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final PostMapper postMapper;
    private final PostContentMapper postContentMapper;
    private final StringRedisTemplate redisTemplate;
    private final RedissonClient redissonClient;
    private final RabbitTemplate rabbitTemplate;
    private final PostSearchService postSearchService;

    private static final String POST_VIEW_COUNT_PREFIX = "post:view:";
    private static final String POST_LIKE_COUNT_PREFIX = "post:like:";
    private static final String POST_LIKE_USER_PREFIX = "post:like:user:";
    private static final String POST_LOCK_PREFIX = "post:lock:";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPost(PostDTO postDTO, Long userId) {
        // 创建帖子主表
        Post post = new Post();
        post.setTitle(postDTO.getTitle());
        post.setSummary(StrUtil.sub(postDTO.getContent(), 0, 200));
        post.setCategoryId(postDTO.getCategoryId());
        post.setAuthorId(userId);
        post.setViewCount(0L);
        post.setLikeCount(0L);
        post.setCommentCount(0L);
        post.setIsTop(false);
        post.setIsEssence(false);
        post.setStatus(1); // 待审核或正常
        
        postMapper.insert(post);
        
        // 创建帖子内容表 (垂直分表)
        PostContent content = new PostContent();
        content.setPostId(post.getId());
        content.setContent(postDTO.getContent());
        postContentMapper.insert(content);
        
        // 发送消息到 MQ (异步处理：ES 索引、通知等)
        rabbitTemplate.convertAndSend("forum.post.create", post.getId());
        
        return post.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updatePost(PostDTO postDTO, Long userId) {
        Long postId = postDTO.getId();
        if (postId == null) {
            throw new BusinessException("帖子 ID 不能为空");
        }
        
        Post existPost = postMapper.selectById(postId);
        if (existPost == null) {
            throw new BusinessException("帖子不存在");
        }
        
        // 权限检查：只有作者可以修改
        if (!existPost.getAuthorId().equals(userId)) {
            throw new BusinessException("无权限修改此帖子");
        }
        
        // 更新主表
        Post updatePost = new Post();
        updatePost.setId(postId);
        updatePost.setTitle(postDTO.getTitle());
        updatePost.setSummary(StrUtil.sub(postDTO.getContent(), 0, 200));
        updatePost.setCategoryId(postDTO.getCategoryId());
        
        postMapper.updateById(updatePost);
        
        // 更新内容表
        LambdaQueryWrapper<PostContent> contentWrapper = new LambdaQueryWrapper<>();
        contentWrapper.eq(PostContent::getPostId, postId);
        PostContent existContent = postContentMapper.selectOne(contentWrapper);
        
        if (existContent != null) {
            PostContent updateContent = new PostContent();
            updateContent.setContent(postDTO.getContent());
            postContentMapper.update(updateContent, contentWrapper);
        } else {
            PostContent newContent = new PostContent();
            newContent.setPostId(postId);
            newContent.setContent(postDTO.getContent());
            postContentMapper.insert(newContent);
        }
        
        // 发送更新消息到 MQ
        rabbitTemplate.convertAndSend("forum.post.update", postId);
        
        // 同步更新 ES 索引
        Post updatedPost = postMapper.selectById(postId);
        postSearchService.indexPost(updatedPost);
        
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deletePost(Long postId, Long userId) {
        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException("帖子不存在");
        }
        
        // 权限检查：作者或管理员可删除
        if (!post.getAuthorId().equals(userId)) {
            throw new BusinessException("无权限删除此帖子");
        }
        
        // 逻辑删除
        post.setDeleted(true);
        postMapper.updateById(post);
        
        // 发送删除消息到 MQ
        rabbitTemplate.convertAndSend("forum.post.delete", postId);
        
        // 从 ES 删除索引
        postSearchService.deletePost(postId);
        
        return true;
    }

    @Override
    public PostDetailVO getPostDetail(Long postId, Long currentUserId) {
        // 先查缓存
        String cacheKey = "post:detail:" + postId;
        // (实际项目中应实现多级缓存，这里简化处理)
        
        Post post = postMapper.selectById(postId);
        if (post == null || post.getDeleted()) {
            throw new BusinessException("帖子不存在");
        }
        
        // 查询内容
        LambdaQueryWrapper<PostContent> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PostContent::getPostId, postId);
        PostContent content = postContentMapper.selectOne(wrapper);
        
        PostDetailVO vo = new PostDetailVO();
        vo.setId(post.getId());
        vo.setTitle(post.getTitle());
        vo.setContent(content != null ? content.getContent() : "");
        vo.setCategoryId(post.getCategoryId());
        vo.setAuthorId(post.getAuthorId());
        vo.setViewCount(post.getViewCount());
        vo.setLikeCount(post.getLikeCount());
        vo.setCommentCount(post.getCommentCount());
        vo.setIsTop(post.getIsTop());
        vo.setIsEssence(post.getIsEssence());
        vo.setCreateTime(post.getCreateTime());
        vo.setUpdateTime(post.getUpdateTime());
        
        // 是否已点赞
        if (currentUserId != null) {
            String likeKey = POST_LIKE_USER_PREFIX + postId;
            Boolean isLiked = redisTemplate.opsForSet().isMember(likeKey, currentUserId.toString());
            vo.setIsLiked(isLiked != null && isLiked);
        }
        
        return vo;
    }

    @Override
    public Page<PostListItemVO> getPostPage(Integer pageNum, Integer pageSize, Long categoryId, String keyword, String sortBy) {
        Page<Post> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Post::getDeleted, false);
        
        if (categoryId != null) {
            wrapper.eq(Post::getCategoryId, categoryId);
        }
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like(Post::getTitle, keyword);
        }
        
        // 排序
        if ("hot".equals(sortBy)) {
            wrapper.orderByDesc(Post::getViewCount, Post::getLikeCount);
        } else if ("newest".equals(sortBy) || StrUtil.isBlank(sortBy)) {
            wrapper.orderByDesc(Post::getIsTop, Post::getCreateTime);
        } else if ("essence".equals(sortBy)) {
            wrapper.eq(Post::getIsEssence, true).orderByDesc(Post::getCreateTime);
        }
        
        Page<Post> postPage = postMapper.selectPage(page, wrapper);
        
        Page<PostListItemVO> voPage = convertToVOPage(postPage);
        return voPage;
    }

    @Override
    public Page<PostListItemVO> getUserPosts(Long userId, Integer pageNum, Integer pageSize) {
        Page<Post> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Post::getDeleted, false)
               .eq(Post::getAuthorId, userId)
               .orderByDesc(Post::getCreateTime);
        
        Page<Post> postPage = postMapper.selectPage(page, wrapper);
        return convertToVOPage(postPage);
    }

    @Override
    public void incrementViewCount(Long postId) {
        String key = POST_VIEW_COUNT_PREFIX + postId;
        redisTemplate.opsForValue().increment(key);
        
        // 异步回写数据库 (实际项目中通过 MQ 或定时任务)
        rabbitTemplate.convertAndSend("forum.post.view", postId);
    }

    @Override
    public Boolean likePost(Long postId, Long userId) {
        String lockKey = POST_LOCK_PREFIX + postId + ":like:" + userId;
        RLock lock = redissonClient.getLock(lockKey);
        
        if (!lock.tryLock()) {
            throw new BusinessException("操作过于频繁");
        }
        
        try {
            String likeUserKey = POST_LIKE_USER_PREFIX + postId;
            String likeCountKey = POST_LIKE_COUNT_PREFIX + postId;
            
            // 检查是否已点赞
            Boolean isLiked = redisTemplate.opsForSet().isMember(likeUserKey, userId.toString());
            if (isLiked != null && isLiked) {
                return false; // 已经点赞过
            }
            
            // 添加点赞记录
            redisTemplate.opsForSet().add(likeUserKey, userId.toString());
            redisTemplate.opsForValue().increment(likeCountKey);
            
            // 异步同步到数据库
            rabbitTemplate.convertAndSend("forum.post.like", postId);
            
            return true;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public Boolean unlikePost(Long postId, Long userId) {
        String likeUserKey = POST_LIKE_USER_PREFIX + postId;
        String likeCountKey = POST_LIKE_COUNT_PREFIX + postId;
        
        // 移除点赞记录
        Long removed = redisTemplate.opsForSet().remove(likeUserKey, userId.toString());
        if (removed != null && removed > 0) {
            redisTemplate.opsForValue().decrement(likeCountKey);
            
            // 异步同步到数据库
            rabbitTemplate.convertAndSend("forum.post.unlike", postId);
            
            return true;
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean toggleTop(Long postId, Boolean isTop) {
        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException("帖子不存在");
        }
        
        Post updatePost = new Post();
        updatePost.setId(postId);
        updatePost.setIsTop(isTop);
        
        return postMapper.updateById(updatePost) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean toggleEssence(Long postId, Boolean isEssence) {
        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException("帖子不存在");
        }
        
        Post updatePost = new Post();
        updatePost.setId(postId);
        updatePost.setIsEssence(isEssence);
        
        int result = postMapper.updateById(updatePost);
        
        if (result > 0) {
            rabbitTemplate.convertAndSend("forum.post.essence", postId);
        }
        
        return result > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean auditPost(Long postId, Integer status) {
        Post post = postMapper.selectById(postId);
        if (post == null) {
            throw new BusinessException("帖子不存在");
        }
        
        Post updatePost = new Post();
        updatePost.setId(postId);
        updatePost.setStatus(status);
        
        return postMapper.updateById(updatePost) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncRedisCountToDb() {
        // 定时任务：将 Redis 中的计数同步到数据库
        // 实际实现需要遍历所有有变化的帖子
    }

    @Override
    public List<PostListItemVO> searchPosts(String keyword, Integer pageNum, Integer pageSize) {
        // 使用 ES 搜索
        org.springframework.data.domain.Page<Post> esPage = postSearchService.searchPosts(keyword, null, pageNum - 1, pageSize);
        
        // 转换为 VO
        return esPage.getContent().stream()
                .map(post -> {
                    PostListItemVO vo = new PostListItemVO();
                    vo.setId(post.getId());
                    vo.setTitle(post.getTitle());
                    vo.setSummary(post.getSummary());
                    vo.setCategoryId(post.getCategoryId());
                    vo.setAuthorId(post.getAuthorId());
                    vo.setViewCount(post.getViewCount());
                    vo.setLikeCount(post.getLikeCount());
                    vo.setCommentCount(post.getCommentCount());
                    vo.setIsTop(post.getIsTop());
                    vo.setIsEssence(post.getIsEssence());
                    vo.setCreateTime(post.getCreateTime());
                    return vo;
                })
                .collect(Collectors.toList());
    }

    private Page<PostListItemVO> convertToVOPage(Page<Post> postPage) {
        Page<PostListItemVO> voPage = new Page<>();
        voPage.setCurrent(postPage.getCurrent());
        voPage.setSize(postPage.getSize());
        voPage.setTotal(postPage.getTotal());
        
        List<PostListItemVO> voList = postPage.getRecords().stream().map(post -> {
            PostListItemVO vo = new PostListItemVO();
            vo.setId(post.getId());
            vo.setTitle(post.getTitle());
            vo.setSummary(post.getSummary());
            vo.setCategoryId(post.getCategoryId());
            vo.setAuthorId(post.getAuthorId());
            vo.setViewCount(post.getViewCount());
            vo.setLikeCount(post.getLikeCount());
            vo.setCommentCount(post.getCommentCount());
            vo.setIsTop(post.getIsTop());
            vo.setIsEssence(post.getIsEssence());
            vo.setCreateTime(post.getCreateTime());
            return vo;
        }).toList();
        
        voPage.setRecords(voList);
        return voPage;
    }
}
