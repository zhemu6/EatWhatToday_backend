package com.shihaolu.ewhat.model.dto.exchangeorder;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.Map;

/**
 * 订单创建请求类
 *
 * @author: lushihao
 * @version: 1.0
 * create:   2025-09-06   3:11
 */
@Data
public class ExchangeOrderAddRequest implements Serializable {

    private static final long serialVersionUID = -5894631529683056073L;

    /**
     * 兑换商品id
     */
    private Long productId;
    /**
     * 兑换数量
     */
    private Integer quantity;
    /**
     * 联系信息
     */
// ExchangeOrder实体类
    private String contactInfo;

    /**
     * 备注
     */
    private String remark;


}
