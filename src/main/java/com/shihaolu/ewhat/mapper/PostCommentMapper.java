package com.shihaolu.ewhat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 动态评论数据库操作
 */
@Mapper
public interface PostCommentMapper extends BaseMapper<PostComment> {

}