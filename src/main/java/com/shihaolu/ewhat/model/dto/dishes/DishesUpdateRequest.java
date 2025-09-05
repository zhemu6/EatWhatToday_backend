package com.shihaolu.ewhat.model.dto.dishes;

import lombok.Data;

import java.io.Serializable;

/**
 * 添加学校请求
 *
 * @author <a href="https://github.com/liyupi">程序员鱼皮</a>
 * @from <a href="https://yupi.icu">编程导航知识星球</a>
 */
@Data
public class DishesUpdateRequest implements Serializable {


    private static final long serialVersionUID = -4983056772335997401L;

    /**
     * id
     */
    private Long id;

    /**
     * 所属食堂ID
     */
    private Integer canteenId;

    /**
     * 菜品名称
     */
    private String name;

    /**
     * 菜品描述
     */
    private String description;

    /**
     * 价格
     */
    private Integer price;

    /**
     * 售卖位置（如：一楼2号窗口）
     */
    private String location;

    /**
     * 状态：1-启用，0-禁用
     */
    private Integer status;


}