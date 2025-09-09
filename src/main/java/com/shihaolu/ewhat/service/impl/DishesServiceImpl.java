package com.shihaolu.ewhat.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shihaolu.ewhat.common.DeleteRequest;
import com.shihaolu.ewhat.common.ErrorCode;
import com.shihaolu.ewhat.constant.CommonConstant;
import com.shihaolu.ewhat.exception.BusinessException;
import com.shihaolu.ewhat.exception.ThrowUtils;
import com.shihaolu.ewhat.mapper.DishesMapper;
import com.shihaolu.ewhat.model.dto.dishes.DishesQueryRequest;
import com.shihaolu.ewhat.model.entity.Canteen;
import com.shihaolu.ewhat.model.entity.Dishes;
import com.shihaolu.ewhat.model.entity.School;
import com.shihaolu.ewhat.model.entity.User;
import com.shihaolu.ewhat.model.enums.StatusEnum;
import com.shihaolu.ewhat.model.vo.CanteenVO;
import com.shihaolu.ewhat.model.vo.DishesVO;
import com.shihaolu.ewhat.service.CanteenService;
import com.shihaolu.ewhat.service.DishesService;
import com.shihaolu.ewhat.service.UserService;
import com.shihaolu.ewhat.utils.SqlUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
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
* @description 针对表【dishes(菜品表)】的数据库操作Service实现
* @createDate 2025-09-06 00:15:37
*/
@Service
public class DishesServiceImpl extends ServiceImpl<DishesMapper, Dishes>
    implements DishesService {
    @Resource
    private CanteenService canteenService;
    @Resource
    private UserService userService;
    @Override
    public void validDishes(Dishes dishes, boolean add) {
        ThrowUtils.throwIf(dishes == null, ErrorCode.PARAMS_ERROR);
        // 从对象中取值
        Long canteenId = dishes.getCanteenId();
        String name = dishes.getName();
        String description = dishes.getDescription();
        Integer price = dishes.getPrice();
        String location = dishes.getLocation();
        Integer status = dishes.getStatus();
        // 如果是添加 那canteenId、price和name都必须非空
        if (add) {
            // 检查 canteenId 是否为空（应该不为空）
            ThrowUtils.throwIf(canteenId == null, ErrorCode.PARAMS_ERROR, "所属食堂ID不能为空");
            // 检查 price 是否为空
            ThrowUtils.throwIf(price == null, ErrorCode.PARAMS_ERROR, "价格不能为空");
            // 检查 name 是否为空
            ThrowUtils.throwIf(StringUtils.isBlank(name), ErrorCode.PARAMS_ERROR, "菜品名称不能为空");
        }
        // 有参数则进行长度校验
        if (StringUtils.isNotBlank(name) && name.length() > 64) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "菜品名称过长");
        }
        if (StringUtils.isNotBlank(description) && description.length() > 500) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "菜品描述过长");
        }
        if (StringUtils.isNotBlank(location) && location.length() > 255) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "位置信息过长");
        }
        // 检查 price 是否为空
        ThrowUtils.throwIf(price <0, ErrorCode.PARAMS_ERROR, "价格设置错误");
      
        // 校验食堂是否存在
        Canteen canteen = canteenService.getById(canteenId);
        ThrowUtils.throwIf(canteen == null, ErrorCode.PARAMS_ERROR, "所属食堂不存在");

        // 状态参数校验
        if (status != null) {
            // 检查状态值是否有效（0或1）
            if (!StatusEnum.isValidValue(status)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "状态值无效");
            }
        }
        
    }

    @Override
    public void deleteDishes(DeleteRequest deleteRequest, HttpServletRequest request) {
        // 1.权限校验
        ThrowUtils.throwIf(deleteRequest == null || deleteRequest.getId() <= 0, ErrorCode.PARAMS_ERROR);
        // 2.获得登陆用户
        User loginUser = userService.getLoginUser(request);
        // 只有管理员可以删除餐品
        ThrowUtils.throwIf(!userService.isAdmin(loginUser), ErrorCode.NO_AUTH_ERROR);
        long dishesId = deleteRequest.getId();
        // 获取餐品
        Dishes dishes = this.getById(dishesId);
        // 餐品不存在
        ThrowUtils.throwIf(dishes == null, ErrorCode.NOT_FOUND_ERROR);
        // 操作数据库
        boolean deleteResult  = this.removeById(dishesId);
        ThrowUtils.throwIf(!deleteResult, ErrorCode.OPERATION_ERROR);
    }

    @Override
    public QueryWrapper<Dishes> getQueryWrapper(DishesQueryRequest dishesQueryRequest) {
        QueryWrapper<Dishes> queryWrapper = new QueryWrapper<>();
        if (dishesQueryRequest == null) {
            return queryWrapper;
        }

        Long id = dishesQueryRequest.getId();
        Long canteenId = dishesQueryRequest.getCanteenId();
        String name = dishesQueryRequest.getName();
        String description = dishesQueryRequest.getDescription();
        Integer price = dishesQueryRequest.getPrice();
        String location = dishesQueryRequest.getLocation();
        
        Integer status = dishesQueryRequest.getStatus();
        String sortField = dishesQueryRequest.getSortField();
        String sortOrder = dishesQueryRequest.getSortOrder();
        
        queryWrapper.eq(ObjectUtils.isNotEmpty(id), "id", id);
        queryWrapper.eq(ObjectUtils.isNotEmpty(canteenId), "canteenId", canteenId);
        queryWrapper.like(StringUtils.isNotBlank(name), "name", name);
        queryWrapper.like(StringUtils.isNotBlank(description), "description", description);
        queryWrapper.eq(ObjectUtils.isNotEmpty(price), "price", price);
        queryWrapper.like(StringUtils.isNotBlank(location), "location", location);

        queryWrapper.eq(ObjectUtils.isNotEmpty(status), "status", status);
        queryWrapper.orderBy(SqlUtils.validSortField(sortField), sortOrder.equals(CommonConstant.SORT_ORDER_ASC),
                sortField);
        return queryWrapper;
    }

    @Override
    public Page<DishesVO> getDishesVOPage(Page<Dishes> dishesPage) {
        List<Dishes> dishesList = dishesPage.getRecords();
        Page<DishesVO>  dishesVOPage = new Page<>(dishesPage.getCurrent(), dishesPage.getSize(), dishesPage.getTotal());
        if (CollUtil.isEmpty(dishesList)) {
            return dishesVOPage;
        }
        // 对象列表 => 封装对象列表
        List<DishesVO> dishesVOList = dishesList.stream().map(DishesVO::objToVo).collect(Collectors.toList());
        dishesVOPage.setRecords(dishesVOList);
        return dishesVOPage;
    }

    @Override
    public List<DishesVO> getDishesVOList(List<Dishes> dishesList) {
        if (dishesList == null || dishesList.isEmpty()) {
            return Collections.emptyList();
        }
        List<DishesVO> list = new ArrayList<>(dishesList.size());
        for (Dishes dishes : dishesList) {
            list.add(DishesVO.objToVo(dishes));
        }
        return list;
    }

}




