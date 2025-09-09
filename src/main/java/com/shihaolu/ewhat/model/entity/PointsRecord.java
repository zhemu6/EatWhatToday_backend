package com.shihaolu.ewhat.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 积分变动记录表
 * @author lushihao
 * @TableName points_record
 */
@TableName(value ="points_record")
@Data
public class PointsRecord implements Serializable {

    private static final long serialVersionUID = 3802737896705117309L;
    /**
     * 
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 用户id
     */
    private Long userId;

    /**
     * 变动积分（正为增加，负为减少）
     */
    private Integer changePoints;

    /**
     * 来源：签到、兑换、抽奖、管理员操作
     */
    private Object sourceType;

    /**
     * 关联来源ID（如签到记录ID、订单ID等）
     */
    private Long sourceId;

    /**
     * 
     */
    private Date createTime;

    /**
     * 
     */
    @TableLogic
    private Integer isDelete;
}