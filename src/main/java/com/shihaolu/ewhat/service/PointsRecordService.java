package com.shihaolu.ewhat.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shihaolu.ewhat.model.dto.pointsrecord.PointsRecordQueryRequest;
import com.shihaolu.ewhat.model.entity.PointsRecord;
import com.shihaolu.ewhat.model.vo.PointsRecordVO;

/**
 * @author lushihao
 * @description 针对表【points_record(积分变动记录表)】的数据库操作Service
 * @createDate 2025-09-06 02:21:58
 */
public interface PointsRecordService extends IService<PointsRecord> {
    /**
     * 记录积分变更
     *
     * @param userId       用户ID
     * @param changePoints 变更积分
     * @param sourceType   来源类型
     * @param sourceId     来源ID
     */
    void recordPointsChange(Long userId, int changePoints, String sourceType, Long sourceId);

    QueryWrapper<PointsRecord> getQueryWrapper(PointsRecordQueryRequest pointsRecordQueryRequest);

    Page<PointsRecordVO> getPointsRecordVOPage(Page<PointsRecord> pointsRecordPage);
}
