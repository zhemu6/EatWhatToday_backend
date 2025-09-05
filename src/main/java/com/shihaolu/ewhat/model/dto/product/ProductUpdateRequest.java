package com.shihaolu.ewhat.model.dto.product;

import lombok.Data;

import java.io.Serializable;

/**
 * 商品更新请求
 *
 * @author 卢世豪
 * @author <a href="https://github.com/liyupi">程序员鱼皮</a>
 * @from <a href="https://yupi.icu">编程导航知识星球</a>
 */
@Data
public class ProductUpdateRequest implements Serializable {


    private static final long serialVersionUID = -4913862412502295292L;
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
     * 商品图片URL
     */
    private String imageUrl;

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