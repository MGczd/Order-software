package com.fg.fgcoffee.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fg.fgcoffee.entity.Comment;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
}
