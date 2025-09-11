package com.shihaolu.ewhat.model.dto.foodpost;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 创建美食动态请求
 * @author lushihao
 */
@Data
public class FoodPostAddRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 关联菜品ID（可选）
     */
    private Long dishesId;

    /**
     * 食堂ID
     */
    private Long canteenId;

    /**
     * 动态标题
     */
    private String title;

    /**
     * 详细评价内容
     */
    private String content;

    /**
     * 图片URL列表
     */
    private List<String> imageUrls;

    /**
     * 推荐指数(1-5星)
     */
    private Integer rating;
}