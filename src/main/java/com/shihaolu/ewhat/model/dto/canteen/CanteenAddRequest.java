package com.shihaolu.ewhat.model.dto.canteen;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 添加食堂请求
 *
 * @author <a href="https://github.com/liyupi">程序员鱼皮</a>
 * @from <a href="https://yupi.icu">编程导航知识星球</a>
 */
@Data
public class CanteenAddRequest implements Serializable {


    private static final long serialVersionUID = 6345516138545257444L;
    /**
     * 所属学校ID
     */
    private Long schoolId;

    /**
     * 食堂名称
     */
    private String name;

    /**
     * 食堂描述
     */
    private String description;

    /**
     * 食堂位置
     */
    private String location;

    /**
     * 营业时间
     */
    private String openingHours;



}