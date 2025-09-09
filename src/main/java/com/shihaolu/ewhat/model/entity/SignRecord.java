package com.shihaolu.ewhat.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 签到记录表
 * @author lushihao
 * @TableName sign_record
 */
@TableName(value ="sign_record")
@Data
public class SignRecord implements Serializable {

    private static final long serialVersionUID = 3802737896705117309L;
    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 签到日期
     */
    private Date signDate;

    /**
     * 获得积分
     */
    private Integer pointsEarned;

    /**
     * 是否连续签到
     */
    private Integer isContinuous;

    /**
     * 连续签到天数
     */
    private Integer continuousDays;

    /**
     * 连续签到奖励积分
     */
    private Integer bonusPoints;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 是否删除
     */
    @TableLogic
    private Integer isDelete;
}