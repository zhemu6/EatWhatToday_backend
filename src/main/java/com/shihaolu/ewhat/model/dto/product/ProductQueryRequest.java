package com.shihaolu.ewhat.model.dto.product;

import com.shihaolu.ewhat.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 产品查询请求
 *
 * @author <a href="https://github.com/liyupi">程序员鱼皮</a>
 * @from <a href="https://yupi.icu">编程导航知识星球</a>
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class ProductQueryRequest extends PageRequest implements Serializable {


    private static final long serialVersionUID = -6704397419363976511L;
    /**
     * id
     */
    private Long id;

    /**
     * 商品名称
     */
    private String name;

    /**
     * 商品描述
     */
    private String description;


    /**
     * 兑换所需积分
     */
    private Integer pointsRequired;

    /**
     * 库存数量，-1表示无限库存
     */
    private Integer stockQuantity;

    /**
     * 状态：1-上架，0-下架
     */
    private Integer status;


}