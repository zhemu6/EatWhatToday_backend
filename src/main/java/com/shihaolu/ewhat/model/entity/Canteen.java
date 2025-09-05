package com.shihaolu.ewhat.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.util.Date;

import lombok.Data;

/**
 * 食堂表
 *
 * @TableName canteen
 */
@TableName(value = "canteen")
@Data
public class Canteen implements Serializable {

    private static final long serialVersionUID = -1771554982713933909L;
    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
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