package com.shihaolu.ewhat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shihaolu.ewhat.model.entity.FoodPost;
import org.apache.ibatis.annotations.Mapper;

/**
 * 美食动态数据库操作
 * @author lushihao
 */
@Mapper
public interface FoodPostMapper extends BaseMapper<FoodPost> {

}