package com.shihaolu.ewhat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 动态收藏 Mapper
 * @author lushihao
 */
public interface PostFavoriteMapper extends BaseMapper<PostFavorite> {

    /**
     * 获取动态的收藏数量
     * @param postId 动态ID
     * @return 收藏数量
     */
    @Select("SELECT COUNT(*) FROM post_favorite WHERE post_id = #{postId} AND is_delete = 0")
    long countByPostId(@Param("postId") Long postId);

    /**
     * 检查用户是否收藏了该动态
     * @param postId 动态ID
     * @param userId 用户ID
     * @return 收藏记录数量
     */
    @Select("SELECT COUNT(*) FROM post_favorite WHERE post_id = #{postId} AND user_id = #{userId} AND is_delete = 0")
    long countByPostIdAndUserId(@Param("postId") Long postId, @Param("userId") Long userId);
}