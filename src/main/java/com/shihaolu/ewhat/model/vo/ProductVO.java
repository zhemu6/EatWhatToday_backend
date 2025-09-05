package com.shihaolu.ewhat.model.vo;

import com.shihaolu.ewhat.model.entity.Dishes;
import com.shihaolu.ewhat.model.entity.Product;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.io.Serializable;

/**
 * 产品VO类
 * @author lushihao
 * @TableName dishes
 */
@Data
public class ProductVO implements Serializable {


    private static final long serialVersionUID = -3935439513271593510L;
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
     * 封装类转对象
     */
    public static Product voToObj(ProductVO productVO) {
        if (productVO == null) {
            return null;
        }
        Product product = new Product();
        BeanUtils.copyProperties(productVO, product);
        return product;
    }

    /**
     * 对象转封装类
     */
    public static ProductVO objToVo(Product product) {
        if (product == null) {
            return null;
        }
        ProductVO productVO = new ProductVO();
        BeanUtils.copyProperties(product, productVO);
        return productVO;
    }
}