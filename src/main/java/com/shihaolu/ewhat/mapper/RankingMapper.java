package com.shihaolu.ewhat.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 榜单 Mapper
 * @author lushihao
 */
public interface RankingMapper extends BaseMapper<Ranking> {

    /**
     * 获取热门菜品数据（按评分和互动量排序）
     * @param period 时间周期
     * @param limit 限制数量
     * @return 菜品排名数据
     */
    @Select("SELECT fp.dishes_id as target_id, 'dishes' as target_type, " +
            "AVG(fp.rating) * 0.6 + (SUM(fp.like_count + fp.comment_count + fp.favorite_count) / COUNT(*)) * 0.4 as score " +
            "FROM food_post fp " +
            "WHERE fp.audit_status = 1 AND fp.is_delete = 0 " +
            "AND fp.create_time >= DATE_SUB(NOW(), INTERVAL #{period} DAY) " +
            "GROUP BY fp.dishes_id " +
            "ORDER BY score DESC " +
            "LIMIT #{limit}")
    List<Ranking> getTopDishesData(@Param("period") int period, @Param("limit") int limit);

    /**
     * 获取人气窗口数据（按动态数量和互动量排序）
     * @param period 时间周期
     * @param limit 限制数量
     * @return 窗口排名数据
     */
    @Select("SELECT fp.canteen_id as target_id, 'canteen' as target_type, " +
            "COUNT(*) * 0.5 + SUM(fp.like_count + fp.comment_count + fp.favorite_count) * 0.5 as score " +
            "FROM food_post fp " +
            "WHERE fp.audit_status = 1 AND fp.is_delete = 0 " +
            "AND fp.create_time >= DATE_SUB(NOW(), INTERVAL #{period} DAY) " +
            "GROUP BY fp.canteen_id " +
            "ORDER BY score DESC " +
            "LIMIT #{limit}")
    List<Ranking> getPopularWindowsData(@Param("period") int period, @Param("limit") int limit);

    /**
     * 获取宝藏美食数据（按收藏率和评分排序，排除热门菜品）
     * @param period 时间周期
     * @param limit 限制数量
     * @return 宝藏美食排名数据
     */
    @Select("SELECT fp.dishes_id as target_id, 'dishes' as target_type, " +
            "(fp.favorite_count * 1.0 / GREATEST(fp.like_count + fp.comment_count + fp.favorite_count, 1)) * 0.7 + AVG(fp.rating) * 0.3 as score " +
            "FROM food_post fp " +
            "WHERE fp.audit_status = 1 AND fp.is_delete = 0 " +
            "AND fp.create_time >= DATE_SUB(NOW(), INTERVAL #{period} DAY) " +
            "AND fp.dishes_id NOT IN (" +
            "  SELECT target_id FROM ranking " +
            "  WHERE ranking_type = 'top_dishes' AND period = #{periodStr} AND is_delete = 0" +
            ") " +
            "GROUP BY fp.dishes_id " +
            "HAVING COUNT(*) >= 3 " +
            "ORDER BY score DESC " +
            "LIMIT #{limit}")
    List<Ranking> getHiddenGemsData(@Param("period") int period, @Param("periodStr") String periodStr, @Param("limit") int limit);

    /**
     * 删除过期榜单
     * @param days 保留天数
     * @return 删除数量
     */
    @Delete("DELETE FROM ranking WHERE create_time < DATE_SUB(NOW(), INTERVAL #{days} DAY)")
    int deleteExpiredRankings(@Param("days") int days);

    /**
     * 生成热门菜品榜单
     * @param period 时间周期
     * @param timeIdentifier 时间标识
     * @return 榜单数据
     */
    default List<Ranking> generateTopDishesRanking(String period, String timeIdentifier) {
        int days = "weekly".equals(period) ? 7 : 30;
        List<Ranking> data = getTopDishesData(days, 10);
        
        for (int i = 0; i < data.size(); i++) {
            Ranking ranking = data.get(i);
            ranking.setRankingType("top_dishes");
            ranking.setPeriod(period);
            ranking.setRankPosition(i + 1);
            ranking.setTimeIdentifier(timeIdentifier);
        }
        
        return data;
    }

    /**
     * 生成人气窗口榜单
     * @param period 时间周期
     * @param timeIdentifier 时间标识
     * @return 榜单数据
     */
    default List<Ranking> generatePopularWindowsRanking(String period, String timeIdentifier) {
        int days = "weekly".equals(period) ? 7 : 30;
        List<Ranking> data = getPopularWindowsData(days, 10);
        
        for (int i = 0; i < data.size(); i++) {
            Ranking ranking = data.get(i);
            ranking.setRankingType("popular_windows");
            ranking.setPeriod(period);
            ranking.setRankPosition(i + 1);
            ranking.setTimeIdentifier(timeIdentifier);
        }
        
        return data;
    }

    /**
     * 生成宝藏美食榜单
     * @param period 时间周期
     * @param timeIdentifier 时间标识
     * @return 榜单数据
     */
    default List<Ranking> generateHiddenGemsRanking(String period, String timeIdentifier) {
        int days = "weekly".equals(period) ? 7 : 30;
        List<Ranking> data = getHiddenGemsData(days, period, 10);
        
        for (int i = 0; i < data.size(); i++) {
            Ranking ranking = data.get(i);
            ranking.setRankingType("hidden_gems");
            ranking.setPeriod(period);
            ranking.setRankPosition(i + 1);
            ranking.setTimeIdentifier(timeIdentifier);
        }
        
        return data;
    }
}