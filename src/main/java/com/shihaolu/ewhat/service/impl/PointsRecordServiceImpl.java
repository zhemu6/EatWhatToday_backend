package com.shihaolu.ewhat.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shihaolu.ewhat.constant.CommonConstant;
import com.shihaolu.ewhat.model.dto.pointsrecord.PointsRecordQueryRequest;
import com.shihaolu.ewhat.model.entity.Dishes;
import com.shihaolu.ewhat.model.entity.PointsRecord;
import com.shihaolu.ewhat.mapper.PointsRecordMapper;
import com.shihaolu.ewhat.model.vo.DishesVO;
import com.shihaolu.ewhat.model.vo.PointsRecordVO;
import com.shihaolu.ewhat.service.PointsRecordService;
import com.shihaolu.ewhat.utils.SqlUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
* @author lushihao
* @description 针对表【points_record(积分变动记录表)】的数据库操作Service实现
* @createDate 2025-09-06 02:21:58
*/
@Service
public class PointsRecordServiceImpl extends ServiceImpl<PointsRecordMapper, PointsRecord>
    implements PointsRecordService {

    @Override
    public void recordPointsChange(Long userId, int changePoints, String sourceType, Long sourceId) {
        PointsRecord pointsRecord = new PointsRecord();
        pointsRecord.setUserId(userId);
        pointsRecord.setChangePoints(changePoints);
        pointsRecord.setSourceType(sourceType);
        pointsRecord.setSourceId(sourceId);
        this.save(pointsRecord);
    }

    @Override
    public QueryWrapper<PointsRecord> getQueryWrapper(PointsRecordQueryRequest pointsRecordQueryRequest) {
        QueryWrapper<PointsRecord> queryWrapper = new QueryWrapper<>();
        if (pointsRecordQueryRequest == null) {
            return queryWrapper;
        }
        Long id = pointsRecordQueryRequest.getId();
        Object sourceType = pointsRecordQueryRequest.getSourceType();

        queryWrapper.eq(ObjectUtils.isNotEmpty(id), "id", id);
        queryWrapper.eq(ObjectUtils.isNotEmpty(sourceType), "sourceType", sourceType);
        Date createTime = pointsRecordQueryRequest.getCreateTime();
        String sortField = pointsRecordQueryRequest.getSortField();
        String sortOrder = pointsRecordQueryRequest.getSortOrder();

        queryWrapper.orderBy(SqlUtils.validSortField(sortField), sortOrder.equals(CommonConstant.SORT_ORDER_ASC),
                sortField);
        return queryWrapper;
    }

    @Override
    public Page<PointsRecordVO> getPointsRecordVOPage(Page<PointsRecord> pointsRecordPage) {
        List<PointsRecord> dishesList = pointsRecordPage.getRecords();
        Page<PointsRecordVO>  pointsRecordVOPage = new Page<>(pointsRecordPage.getCurrent(), pointsRecordPage.getSize(), pointsRecordPage.getTotal());
        if (CollUtil.isEmpty(dishesList)) {
            return pointsRecordVOPage;
        }
        // 对象列表 => 封装对象列表
        List<PointsRecordVO> pointsRecordVOList = dishesList.stream().map(PointsRecordVO::objToVo).collect(Collectors.toList());
        pointsRecordVOPage.setRecords(pointsRecordVOList);
        return pointsRecordVOPage;
    }


}




