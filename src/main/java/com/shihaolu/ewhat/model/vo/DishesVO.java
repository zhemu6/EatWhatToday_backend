package com.shihaolu.ewhat.model.vo;

import com.shihaolu.ewhat.model.entity.Dishes;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.io.Serializable;

/**
 * 菜品VO类
 * @author lushihao
 * @TableName dishes
 */
@Data
public class DishesVO implements Serializable {


    private static final long serialVersionUID = -8161966920916261995L;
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
     * 封装类转对象
     */
    public static Dishes voToObj(DishesVO dishesVO) {
        if (dishesVO == null) {
            return null;
        }
        Dishes dishes = new Dishes();
        BeanUtils.copyProperties(dishesVO, dishes);
        return dishes;
    }

    /**
     * 对象转封装类
     */
    public static DishesVO objToVo(Dishes dishes) {
        if (dishes == null) {
            return null;
        }
        DishesVO dishesVO = new DishesVO();
        BeanUtils.copyProperties(dishes, dishesVO);
        return dishesVO;
    }
}