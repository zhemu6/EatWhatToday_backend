package com.shihaolu.ewhat.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.util.Date;

import lombok.Data;

/**
 * 兑换订单表
 *
 * @author lushihao
 * @TableName exchange_order
 */
@TableName(value = "exchange_order")
@Data
public class ExchangeOrder implements Serializable {

    private static final long serialVersionUID = -8467372462305777698L;
    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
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
     * 使用积分
     */
    private Integer pointsUsed;

    /**
     * 兑换数量
     */
    private Integer quantity;

    /**
     * 订单状态：1-待处理，2-已接受，3-已完成，4-已取消
     */
    private Integer status;

    /**
     * 联系信息（姓名、电话、地址等）
     */
    private Object contactInfo;

    /**
     * 用户所在学校ID
     */
    private Long schoolId;

    /**
     * 备注信息
     */
    private String remark;

    /**
     * 密钥值，用于兑换商品
     */
    private String secretKey;

    /**
     * 处理时间
     */
    private Date processedAt;

    /**
     * 完成时间
     */
    private Date completedAt;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 是否删除
     */
    @TableLogic
    private Integer isDelete;
}