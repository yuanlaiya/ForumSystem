package com.forum.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 附件实体类 (图片、文件等)
 */
@Data
@TableName("t_attachment")
public class Attachment implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键 ID (雪花算法)
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 关联业务 ID (如帖子 ID、评论 ID)
     */
    private Long bizId;

    /**
     * 业务类型 (POST, COMMENT, AVATAR 等)
     */
    private String bizType;

    /**
     * 文件原始名称
     */
    private String originalName;

    /**
     * 文件存储名称 (UUID)
     */
    private String storedName;

    /**
     * 文件路径 (MinIO bucket/path)
     */
    private String filePath;

    /**
     * 文件 URL (访问地址)
     */
    private String fileUrl;

    /**
     * 文件大小 (字节)
     */
    private Long fileSize;

    /**
     * 文件类型 (image/png, application/pdf 等)
     */
    private String fileType;

    /**
     * 上传用户 ID
     */
    private Long uploadUserId;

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
}
