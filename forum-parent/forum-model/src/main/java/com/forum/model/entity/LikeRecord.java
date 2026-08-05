package com.forum.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 点赞记录实体类 (用于去重和统计)
 */
@Data
@TableName("t_like_record")
public class LikeRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键 ID (雪花算法)
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 用户 ID
     */
    private Long userId;

    /**
     * 业务类型 (POST, COMMENT)
     */
    private String bizType;

    /**
     * 业务 ID (帖子 ID 或评论 ID)
     */
    private Long bizId;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 逻辑删除 (0:未删除 1:已删除)
     */
    @TableLogic
    private Integer deleted;

    /**
     * 唯一索引：user_id + biz_type + biz_id (防止重复点赞)
     */
}
