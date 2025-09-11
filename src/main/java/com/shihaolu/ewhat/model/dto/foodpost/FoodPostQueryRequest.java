package com.shihaolu.ewhat.model.dto.foodpost;

import com.shihaolu.ewhat.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 查询美食动态请求
 * @author lushihao
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class FoodPostQueryRequest extends PageRequest implements Serializable {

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
     * 评分
     */
    private Integer rating;

    /**
     * 审核状态：0-待审核，1-通过，2-拒绝
     */
    private Integer auditStatus;

    /**
     * 搜索词
     */
    private String searchText;


    private static final long serialVersionUID = 1L;
}