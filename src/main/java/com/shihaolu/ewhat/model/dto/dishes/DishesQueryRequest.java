package com.shihaolu.ewhat.model.dto.dishes;

import com.shihaolu.ewhat.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 菜品查询请求
 *
 * @author <a href="https://github.com/liyupi">程序员鱼皮</a>
 * @from <a href="https://yupi.icu">编程导航知识星球</a>
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class DishesQueryRequest extends PageRequest implements Serializable {


    private static final long serialVersionUID = 873372347430233695L;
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