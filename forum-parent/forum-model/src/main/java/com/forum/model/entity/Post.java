package com.forum.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 帖子实体类 (主表)
 */
@Data
@TableName("t_post")
public class Post implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键 ID (雪花算法)
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 标题
     */
    private String title;

    /**
     * 摘要 (自动生成或手动填写)
     */
    private String summary;

    /**
     * 作者 ID
     */
    private Long authorId;

    /**
     * 作者昵称 (冗余字段，方便查询)
     */
    private String authorNickname;

    /**
     * 作者头像 (冗余字段)
     */
    private String authorAvatar;

    /**
     * 分类 ID
     */
    private Long categoryId;

    /**
     * 分类名称 (冗余字段)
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
     * 收藏数
     */
    private Long favoriteCount;

    /**
     * 是否置顶 (0:否 1:是)
     */
    private Integer isTop;

    /**
     * 是否精华 (0:否 1:是)
     */
    private Integer isEssence;

    /**
     * 状态 (0:草稿 1:已发布 2:已下架)
     */
    private Integer status;

    /**
     * 版本号 (乐观锁)
     */
    @Version
    private Integer version;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除 (0:未删除 1:已删除)
     */
    @TableLogic
    private Integer deleted;
}
