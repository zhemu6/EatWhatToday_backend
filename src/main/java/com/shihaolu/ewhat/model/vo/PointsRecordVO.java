package com.shihaolu.ewhat.model.vo;

import com.shihaolu.ewhat.model.entity.PointsRecord;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.io.Serializable;
import java.util.Date;

/**
 * 积分变更VO类
 *
 * @author lushihao
 */
@Data
public class PointsRecordVO implements Serializable {


    private static final long serialVersionUID = -7173434036808904369L;
    /**
     * id
     */
    private Long id;
    /**
     * 变动积分（正为增加，负为减少）
     */
    private Integer changePoints;

    /**
     * 来源：签到、兑换、抽奖、管理员操作
     */
    private Object sourceType;

    /**
     *
     */
    private Date createTime;
    

    /**
     * 封装类转对象
     */
    public static PointsRecord voToObj(PointsRecordVO pointsRecordVO) {
        if (pointsRecordVO == null) {
            return null;
        }
        PointsRecord pointsRecord = new PointsRecord();
        BeanUtils.copyProperties(pointsRecordVO, pointsRecord);
        return pointsRecord;
    }

    /**
     * 对象转封装类
     */
    public static PointsRecordVO objToVo(PointsRecord pointsRecord) {
        if (pointsRecord == null) {
            return null;
        }
        PointsRecordVO pointsRecordVO = new PointsRecordVO();
        BeanUtils.copyProperties(pointsRecord, pointsRecordVO);
        return pointsRecordVO;
    }
}