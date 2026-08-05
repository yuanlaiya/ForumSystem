package com.forum.dao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.forum.model.entity.PostContent;
import org.apache.ibatis.annotations.Mapper;

/**
 * 帖子内容 Mapper 接口
 */
@Mapper
public interface PostContentMapper extends BaseMapper<PostContent> {
}
