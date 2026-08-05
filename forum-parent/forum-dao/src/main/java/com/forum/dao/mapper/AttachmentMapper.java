package com.forum.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.forum.model.entity.Attachment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 附件 Mapper 接口
 */
@Mapper
public interface AttachmentMapper extends BaseMapper<Attachment> {
}
