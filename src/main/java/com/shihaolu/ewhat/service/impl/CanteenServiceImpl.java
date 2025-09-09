package com.shihaolu.ewhat.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shihaolu.ewhat.common.DeleteRequest;
import com.shihaolu.ewhat.common.ErrorCode;
import com.shihaolu.ewhat.constant.CommonConstant;
import com.shihaolu.ewhat.exception.BusinessException;
import com.shihaolu.ewhat.exception.ThrowUtils;
import com.shihaolu.ewhat.mapper.CanteenMapper;
import com.shihaolu.ewhat.model.dto.canteen.CanteenQueryRequest;
import com.shihaolu.ewhat.model.entity.Canteen;
import com.shihaolu.ewhat.model.entity.Dishes;
import com.shihaolu.ewhat.model.entity.School;
import com.shihaolu.ewhat.model.entity.User;
import com.shihaolu.ewhat.model.enums.StatusEnum;
import com.shihaolu.ewhat.model.vo.CanteenVO;
import com.shihaolu.ewhat.model.vo.DishesVO;
import com.shihaolu.ewhat.model.vo.SchoolVO;
import com.shihaolu.ewhat.service.CanteenService;
import com.shihaolu.ewhat.service.SchoolService;
import com.shihaolu.ewhat.service.UserService;
import com.shihaolu.ewhat.utils.SqlUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author lushihao
 * @description 针对表【canteen(食堂表)】的数据库操作Service实现
 * @createDate 2025-09-06 00:18:21
 */
@Service
public class CanteenServiceImpl extends ServiceImpl<CanteenMapper, Canteen>
        implements CanteenService {

    @Resource
    private UserService userService;

    @Resource
    private SchoolService schoolService;
    @Override
    public void validCanteen(Canteen canteen, boolean add) {
        if (canteen == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Long schoolId = canteen.getSchoolId();
        String name = canteen.getName();
        String description = canteen.getDescription();
        String location = canteen.getLocation();
        String openingHours = canteen.getOpeningHours();
        Integer status = canteen.getStatus();
        // 如果是添加 那schoolId和name都必须非空
        if (add) {
            // 检查 schoolId 是否为空（应该不为空）
            ThrowUtils.throwIf(schoolId == null, ErrorCode.PARAMS_ERROR, "所属学校不能为空");
            // 检查 name 是否为空
            ThrowUtils.throwIf(StringUtils.isBlank(name), ErrorCode.PARAMS_ERROR, "食堂名称不能为空");
        }
        // 有参数则进行长度校验
        if (StringUtils.isNotBlank(name) && name.length() > 64) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "食堂名称过长");
        }
        if (StringUtils.isNotBlank(description) && description.length() > 500) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "食堂描述过长");
        }
        if (StringUtils.isNotBlank(location) && location.length() > 255) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "位置信息过长");
        }
        if (StringUtils.isNotBlank(openingHours) && openingHours.length() > 128) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "营业时间描述过长");
        }
        // 校验学校是否存在
        School school = schoolService.getById(schoolId);
        ThrowUtils.throwIf(school == null, ErrorCode.PARAMS_ERROR, "所属学校不存在");

        // 状态参数校验
        if (status != null) {
            // 检查状态值是否有效（0或1）
            if (!StatusEnum.isValidValue(status)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "状态值无效");
            }
        }


    }

    @Override
    public void deleteCanteen(DeleteRequest deleteRequest, HttpServletRequest request) {
        // 1.权限校验
        ThrowUtils.throwIf(deleteRequest == null || deleteRequest.getId() <= 0, ErrorCode.PARAMS_ERROR);
        // 2.获得登陆用户
        User loginUser = userService.getLoginUser(request);
        // 只有管理员可以删除食堂
        ThrowUtils.throwIf(!userService.isAdmin(loginUser), ErrorCode.NO_AUTH_ERROR);
        long canteenId = deleteRequest.getId();
        // 获取食堂
        Canteen canteen = this.getById(canteenId);
        // 食堂不存在
        ThrowUtils.throwIf(canteen == null, ErrorCode.NOT_FOUND_ERROR);
        // 操作数据库
        boolean deleteResult  = this.removeById(canteenId);
        ThrowUtils.throwIf(!deleteResult, ErrorCode.OPERATION_ERROR);
    }

    @Override
    public QueryWrapper<Canteen> getQueryWrapper(CanteenQueryRequest canteenQueryRequest) {
        QueryWrapper<Canteen> queryWrapper = new QueryWrapper<>();
        if (canteenQueryRequest == null) {
            return queryWrapper;
        }
        Long id = canteenQueryRequest.getId();
        Long schoolId = canteenQueryRequest.getSchoolId();
        String name = canteenQueryRequest.getName();
        String description = canteenQueryRequest.getDescription();
        String location = canteenQueryRequest.getLocation();
        String openingHours = canteenQueryRequest.getOpeningHours();

        Integer status = canteenQueryRequest.getStatus();
        String sortField = canteenQueryRequest.getSortField();
        String sortOrder = canteenQueryRequest.getSortOrder();

        // 拼接查询条件
        queryWrapper.eq(ObjectUtils.isNotEmpty(id), "id", id);
        queryWrapper.eq(ObjectUtils.isNotEmpty(schoolId), "schoolId", schoolId);
        queryWrapper.like(StringUtils.isNotBlank(name), "name", name);
        queryWrapper.like(StringUtils.isNotBlank(description), "description", description);
        queryWrapper.like(StringUtils.isNotBlank(location), "location", location);
        queryWrapper.like(StringUtils.isNotBlank(openingHours), "openingHours", openingHours);

        queryWrapper.eq(ObjectUtils.isNotEmpty(status), "status", status);
        queryWrapper.orderBy(SqlUtils.validSortField(sortField), sortOrder.equals(CommonConstant.SORT_ORDER_ASC),
                sortField);
        return queryWrapper;
    }

    @Override
    public Page<CanteenVO> getCanteenVOPage(Page<Canteen> canteenPage) {
        List<Canteen> canteenList = canteenPage.getRecords();
        Page<CanteenVO>  canteenVOPage = new Page<>(canteenPage.getCurrent(), canteenPage.getSize(), canteenPage.getTotal());
        if (CollUtil.isEmpty(canteenList)) {
            return canteenVOPage;
        }
        // 对象列表 => 封装对象列表
        List<CanteenVO> canteenVOList = canteenList.stream().map(CanteenVO::objToVo).collect(Collectors.toList());
        canteenVOPage.setRecords(canteenVOList);
        return canteenVOPage;
    }

    @Override
    public List<CanteenVO> getCanteenVOList(List<Canteen> canteenList) {
        if (canteenList == null || canteenList.isEmpty()) {
            // 或者 new ArrayList<>()
            return Collections.emptyList();
        }
        List<CanteenVO> list = new ArrayList<>(canteenList.size());
        for (Canteen  canteen : canteenList) {
            list.add(CanteenVO.objToVo(canteen));
        }
        return list;
    }
}




