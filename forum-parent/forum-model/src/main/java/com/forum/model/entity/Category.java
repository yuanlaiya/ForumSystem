package com.forum.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 分类/版块实体类
 */
@Data
@TableName("t_category")
public class Category implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键 ID (雪花算法)
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 分类名称
     */
    private String name;

    /**
     * 分类描述
     */
    private String description;

    /**
     * 父分类 ID (0 表示一级分类)
     */
    private Long parentId;

    /**
     * 层级
     */
    private Integer level;

    /**
     * 排序值 (越小越靠前)
     */
    private Integer sort;

    /**
     * 图标 URL
     */
    private String icon;

    /**
     * 帖子数量 (冗余)
     */
    private Long postCount;

    /**
     * 状态 (0:禁用 1:启用)
     */
    private Integer status;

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
