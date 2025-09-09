package com.shihaolu.ewhat.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shihaolu.ewhat.annotation.AuthCheck;
import com.shihaolu.ewhat.common.BaseResponse;
import com.shihaolu.ewhat.common.DeleteRequest;
import com.shihaolu.ewhat.common.ErrorCode;
import com.shihaolu.ewhat.common.ResultUtils;
import com.shihaolu.ewhat.constant.UserConstant;
import com.shihaolu.ewhat.exception.BusinessException;
import com.shihaolu.ewhat.exception.ThrowUtils;
import com.shihaolu.ewhat.model.dto.canteen.CanteenAddRequest;
import com.shihaolu.ewhat.model.dto.canteen.CanteenQueryRequest;
import com.shihaolu.ewhat.model.dto.canteen.CanteenUpdateRequest;
import com.shihaolu.ewhat.model.dto.dishes.DishesQueryRequest;
import com.shihaolu.ewhat.model.dto.pointsrecord.PointsRecordQueryRequest;
import com.shihaolu.ewhat.model.entity.*;
import com.shihaolu.ewhat.model.enums.ExchangeOrderStatusEnum;
import com.shihaolu.ewhat.model.enums.StatusEnum;
import com.shihaolu.ewhat.model.vo.*;
import com.shihaolu.ewhat.service.CanteenService;
import com.shihaolu.ewhat.service.PointsRecordService;
import com.shihaolu.ewhat.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author: lushihao
 * @version: 1.0
 * create:   2025-09-05   23:00
 */

@RestController
@RequestMapping("/point_record")
@Slf4j
public class PointsRecoedController {

    @Resource
    private CanteenService canteenService;

    @Resource
    private UserService userService;
    @Resource
    private PointsRecordService pointsRecordService;

    /**
     * 获取我的积分兑换变更(分页)
     *
     * @param pointsRecordQueryRequest
     * @return
     */
    @PostMapping("/list/page/vo")
    public BaseResponse<Page<PointsRecordVO>> listPointsRecordVOByPage(@RequestBody PointsRecordQueryRequest pointsRecordQueryRequest
    ) {
        long current = pointsRecordQueryRequest.getCurrent();
        long size = pointsRecordQueryRequest.getPageSize();
        // 限制爬虫
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
        QueryWrapper<PointsRecord> queryWrapper = pointsRecordService.getQueryWrapper(pointsRecordQueryRequest);
        // 返回给前端的必须是status非空的
        Page<PointsRecord> pointsRecordPage = pointsRecordService.page(new Page<>(current, size), queryWrapper
        );
        return ResultUtils.success(pointsRecordService.getPointsRecordVOPage(pointsRecordPage));
    }
    
    

}

