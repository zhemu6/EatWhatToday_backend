package com.shihaolu.ewhat.model.dto.exchangeorder;

import com.shihaolu.ewhat.common.PageRequest;
import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * 订单创建请求类
 *
 * @author: lushihao
 * @version: 1.0
 * create:   2025-09-06   3:11
 */
@Data
public class ExchangeOrderQueryRequest extends PageRequest implements Serializable {


    private static final long serialVersionUID = 3023839222217008599L;

    /**
     * id
     */
    private Long id;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 商品ID
     */
    private Long productId;

    /**
     * 商品名称（冗余字段，防止商品删除后无法查看）
     */
    private String productName;

    /**
     * 订单状态：1-待处理，2-已接受，3-已完成，4-已取消
     */
    private Integer status;


    /**
     * 用户所在学校ID
     */
    private Long schoolId;


    /**
     * 密钥值，用于兑换商品
     */
    private String secretKey;
}
