package com.forum.model.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 帖子列表项 VO
 */
@Data
public class PostListItemVO {

    /**
     * 帖子 ID
     */
    private Long id;

    /**
     * 标题
     */
    private String title;

    /**
     * 摘要
     */
    private String summary;

    /**
     * 作者 ID
     */
    private Long authorId;

    /**
     * 作者昵称
     */
    private String authorNickname;

    /**
     * 作者头像
     */
    private String authorAvatar;

    /**
     * 分类 ID
     */
    private Long categoryId;

    /**
     * 分类名称
     */
    private String categoryName;

    /**
     * 浏览量
     */
    private Long viewCount;

    /**
     * 点赞数
     */
    private Long likeCount;

    /**
     * 评论数
     */
    private Long commentCount;

    /**
     * 是否置顶
     */
    private Integer isTop;

    /**
     * 是否精华
     */
    private Integer isEssence;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
