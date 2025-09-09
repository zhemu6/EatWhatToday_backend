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
import com.shihaolu.ewhat.model.dto.dishes.DishesAddRequest;
import com.shihaolu.ewhat.model.dto.dishes.DishesQueryRequest;
import com.shihaolu.ewhat.model.dto.dishes.DishesUpdateRequest;
import com.shihaolu.ewhat.model.entity.Canteen;
import com.shihaolu.ewhat.model.entity.Dishes;
import com.shihaolu.ewhat.model.entity.User;
import com.shihaolu.ewhat.model.enums.StatusEnum;
import com.shihaolu.ewhat.model.vo.CanteenVO;
import com.shihaolu.ewhat.model.vo.DishesVO;
import com.shihaolu.ewhat.service.DishesService;
import com.shihaolu.ewhat.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * @author: lushihao
 * @version: 1.0
 * create:   2025-09-05   23:00
 */

@RestController
@RequestMapping("/dishes")
@Slf4j
public class DishesController {

    @Resource
    private DishesService dishesService;

    @Resource
    private UserService userService;

    /**
     * 添加食堂
     *
     * @param dishesAddRequest
     * @param request
     * @return
     */
    @PostMapping("/add")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Long> addDishes(@RequestBody DishesAddRequest dishesAddRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(dishesAddRequest == null, ErrorCode.PARAMS_ERROR);
        // 2.Huode
        User loginUser = userService.getLoginUser(request);
        // 只有管理员可以添加食堂
        ThrowUtils.throwIf(!userService.isAdmin(loginUser), ErrorCode.NO_AUTH_ERROR);
        // 创建食堂
        Dishes dishes = new Dishes();
        BeanUtils.copyProperties(dishesAddRequest, dishes);
        dishesService.validDishes(dishes, true);
        boolean result = dishesService.save(dishes);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(dishes.getId());
    }


    /**
     * 删除食堂
     *
     * @param deleteRequest
     * @param request
     * @return
     */
    @PostMapping("/delete")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> deleteDishes(@RequestBody DeleteRequest deleteRequest, HttpServletRequest request) {
        dishesService.deleteDishes(deleteRequest, request);
        return ResultUtils.success(true);
    }


    /**
     * 更新（仅管理员）
     *
     * @param dishesUpdateRequest
     * @return
     */
    @PostMapping("/update")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> updateDishes(@RequestBody DishesUpdateRequest dishesUpdateRequest) {
        if (dishesUpdateRequest == null || dishesUpdateRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Dishes dishes = new Dishes();
        BeanUtils.copyProperties(dishesUpdateRequest, dishes);
        // 校验dishes的参数
        // 参数校验 add取false
        dishesService.validDishes(dishes, false);
        long dishesId = dishesUpdateRequest.getId();
        // 判断是否存在
        Dishes oldDishes = dishesService.getById(dishesId);
        ThrowUtils.throwIf(oldDishes == null, ErrorCode.NOT_FOUND_ERROR);
        boolean result = dishesService.updateById(dishes);
        return ResultUtils.success(result);
    }

    /**
     * 分页获取列表（仅管理员）
     *
     * @param dishesQueryRequest
     * @return
     */
    @PostMapping("/list/page")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<Dishes>> listDishesByPage(@RequestBody DishesQueryRequest dishesQueryRequest) {
        long current = dishesQueryRequest.getCurrent();
        long size = dishesQueryRequest.getPageSize();
        Page<Dishes> dishesPage = dishesService.page(new Page<>(current, size),
                dishesService.getQueryWrapper(dishesQueryRequest));
        return ResultUtils.success(dishesPage);
    }

    /**
     * 分页获取列表（封装类）
     *
     * @param dishesQueryRequest
     * @return
     */
    @PostMapping("/list/page/vo")
    public BaseResponse<Page<DishesVO>> listDishesVOByPage(@RequestBody DishesQueryRequest dishesQueryRequest
    ) {
        long current = dishesQueryRequest.getCurrent();
        long size = dishesQueryRequest.getPageSize();
        // 限制爬虫
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
        QueryWrapper<Dishes> queryWrapper = dishesService.getQueryWrapper(dishesQueryRequest);
        // 返回给前端的必须是status非空的
        queryWrapper.eq("status", StatusEnum.ENABLED.getValue());
        Page<Dishes> dishesPage = dishesService.page(new Page<>(current, size), queryWrapper
        );
        return ResultUtils.success(dishesService.getDishesVOPage(dishesPage));
    }

    /**
     * 获取菜品列表（非分页）
     *
     * @param dishesQueryRequest 查询条件
     * @return 菜品列表
     */
    @PostMapping("/list/vo")
    public BaseResponse<List<DishesVO>> listDishesVO(@RequestBody DishesQueryRequest dishesQueryRequest) {
        // 创建查询条件
        QueryWrapper<Dishes> queryWrapper = dishesService.getQueryWrapper(dishesQueryRequest);

        // 只返回启用的菜品
        queryWrapper.eq("status", StatusEnum.ENABLED.getValue());

        // 获取菜品列表
        List<Dishes> dishesList = dishesService.list(queryWrapper);

        // 转换为VO列表
        List<DishesVO> dishesVOList = dishesService.getDishesVOList(dishesList);

        return ResultUtils.success(dishesVOList);
    }

    @GetMapping("/get")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Dishes> getDishesById(long id, HttpServletRequest request) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        // 查询数据库
        Dishes dishes = dishesService.getById(id);
        ThrowUtils.throwIf(dishes == null, ErrorCode.NOT_FOUND_ERROR);
        // 获取封装类
        return ResultUtils.success(dishes);
    }


    @GetMapping("/get/vo")
    public BaseResponse<DishesVO> getDishesVOById(long id, HttpServletRequest request) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        // 查询数据库
        Dishes dishes = dishesService.getById(id);
        ThrowUtils.throwIf(dishes == null, ErrorCode.NOT_FOUND_ERROR);
        return ResultUtils.success(DishesVO.objToVo(dishes));
    }
    
}

