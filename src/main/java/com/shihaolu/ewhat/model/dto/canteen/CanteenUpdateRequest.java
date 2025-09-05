package com.shihaolu.ewhat.model.dto.canteen;

import lombok.Data;

import java.io.Serializable;

/**
 * 添加食堂请求
 *
 * @author <a href="https://github.com/liyupi">程序员鱼皮</a>
 * @from <a href="https://yupi.icu">编程导航知识星球</a>
 */
@Data
public class CanteenUpdateRequest implements Serializable {


    private static final long serialVersionUID = -4913862412502295292L;
    /**
     * id
     */
    private Long id;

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

    /**
     * 状态：1-营业，0-停业
     */
    private Integer status;
}