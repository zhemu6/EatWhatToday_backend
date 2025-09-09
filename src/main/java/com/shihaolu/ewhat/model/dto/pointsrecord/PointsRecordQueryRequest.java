package com.shihaolu.ewhat.model.dto.pointsrecord;

import com.shihaolu.ewhat.common.PageRequest;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 积分查询请求类
 *
 * @author: lushihao
 * @version: 1.0
 * create:   2025-09-06   3:11
 */
@Data
public class PointsRecordQueryRequest extends PageRequest implements Serializable {


    private static final long serialVersionUID = 4993206903097189178L;

    /**
     * id
     */
    private Long id;

    /**
     * 来源：签到、兑换、抽奖、管理员操作
     */
    private Object sourceType;
    /**
     * 创建时间
     */
    private Date createTime;

}
