package com.shihaolu.ewhat.model.vo;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.shihaolu.ewhat.model.entity.FoodPost;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 美食动态视图
 * @author lushihao
 */
@Data
public class FoodPostVO implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 用户 id
     */
    private Long userId;

    /**
     * 菜品 id
     */
    private Long dishesId;

    /**
     * 食堂 id
     */
    private Long canteenId;

    /**
     * 标题
     */
    private String title;

    /**
     * 内容
     */
    private String content;

    /**
     * 图片URL列表
     */
    private List<String> imageUrls;

    /**
     * 评分（1-5星）
     */
    private Integer rating;

    /**
     * 审核状态：0-待审核，1-通过，2-拒绝
     */
    private Integer auditStatus;

    /**
     * 点赞数
     */
    private Integer likeCount;

    /**
     * 评论数
     */
    private Integer commentCount;

    /**
     * 收藏数
     */
    private Integer favoriteCount;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 创建用户信息
     */
    private UserVO user;

    /**
     * 菜品信息
     */
    private DishesVO dishes;

    /**
     * 食堂信息
     */
    private CanteenVO canteen;

    /**
     * 是否已点赞
     */
    private Boolean hasLiked;

    /**
     * 是否已收藏
     */
    private Boolean hasFavorited;

    /**
     * 包装类转对象
     *
     * @param foodPostVO
     * @return
     */
    public static FoodPost voToObj(FoodPostVO foodPostVO) {
        if (foodPostVO == null) {
            return null;
        }
        FoodPost foodPost = new FoodPost();
        BeanUtils.copyProperties(foodPostVO, foodPost);
        List<String> imageUrlList = foodPostVO.getImageUrls();
        if (imageUrlList != null) {
            Gson gson = new Gson();
            foodPost.setImageUrls(gson.toJson(imageUrlList));
        }
        return foodPost;
    }

    /**
     * 对象转包装类
     *
     * @param foodPost
     * @return
     */
    public static FoodPostVO objToVo(FoodPost foodPost) {
        if (foodPost == null) {
            return null;
        }
        FoodPostVO foodPostVO = new FoodPostVO();
        BeanUtils.copyProperties(foodPost, foodPostVO);
        String imageUrls = foodPost.getImageUrls();
        if (imageUrls != null && !imageUrls.isEmpty()) {
            Gson gson = new Gson();
            foodPostVO.setImageUrls(gson.fromJson(imageUrls, new TypeToken<List<String>>() {
            }.getType()));
        }
        return foodPostVO;
    }

    private static final long serialVersionUID = 1L;
}