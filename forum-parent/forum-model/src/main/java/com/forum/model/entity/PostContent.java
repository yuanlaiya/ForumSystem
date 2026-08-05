package com.forum.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 帖子内容详情表 (垂直分表，存储大文本)
 */
@Data
@TableName("t_post_content")
public class PostContent implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键 ID (与 t_post.id 一致)
     */
    @TableId(type = IdType.INPUT)
    private Long id;

    /**
     * 帖子内容 (支持 Markdown/HTML)
     */
    private String content;

    /**
     * 内容版本 (用于内容历史追溯)
     */
    private Integer contentVersion;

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
