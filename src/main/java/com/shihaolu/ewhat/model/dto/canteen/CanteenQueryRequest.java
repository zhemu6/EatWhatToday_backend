package com.shihaolu.ewhat.model.dto.canteen;

import com.shihaolu.ewhat.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 学校查询请求
 *
 * @author <a href="https://github.com/liyupi">程序员鱼皮</a>
 * @from <a href="https://yupi.icu">编程导航知识星球</a>
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CanteenQueryRequest extends PageRequest implements Serializable {


    private static final long serialVersionUID = 3332823144817218823L;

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
     * 状态：1-启用，0-禁用
     */
    private Integer status;


}