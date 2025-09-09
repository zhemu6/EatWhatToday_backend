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
import com.shihaolu.ewhat.model.entity.Canteen;
import com.shihaolu.ewhat.model.entity.Dishes;
import com.shihaolu.ewhat.model.entity.User;
import com.shihaolu.ewhat.model.enums.StatusEnum;
import com.shihaolu.ewhat.model.vo.CanteenVO;
import com.shihaolu.ewhat.model.vo.DishesVO;
import com.shihaolu.ewhat.service.CanteenService;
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
@RequestMapping("/canteen")
@Slf4j
public class CanteenController {

    @Resource
    private CanteenService canteenService;

    @Resource
    private UserService userService;

    /**
     * 添加食堂
     *
     * @param canteenAddRequest
     * @param request
     * @return
     */
    @PostMapping("/add")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Long> addCanteen(@RequestBody CanteenAddRequest canteenAddRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(canteenAddRequest==null,ErrorCode.PARAMS_ERROR);
        // 2.Huode
        User loginUser = userService.getLoginUser(request);
        // 只有管理员可以添加食堂
        ThrowUtils.throwIf(!userService.isAdmin(loginUser), ErrorCode.NO_AUTH_ERROR);
        // 创建食堂
        Canteen canteen = new Canteen();
        BeanUtils.copyProperties(canteenAddRequest, canteen);
        canteenService.validCanteen(canteen, true);
        boolean result = canteenService.save(canteen);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(canteen.getId());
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
    public BaseResponse<Boolean> deleteCanteen(@RequestBody DeleteRequest deleteRequest, HttpServletRequest request) {
        canteenService.deleteCanteen(deleteRequest, request);
        return ResultUtils.success(true);
    }



    /**
     * 更新（仅管理员）
     *
     * @param canteenUpdateRequest
     * @return
     */
    @PostMapping("/update")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> updateCanteen(@RequestBody CanteenUpdateRequest canteenUpdateRequest) {
        if (canteenUpdateRequest == null || canteenUpdateRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Canteen canteen = new Canteen();
        BeanUtils.copyProperties(canteenUpdateRequest, canteen);
        // 校验canteen的参数
        // 参数校验 add取false
        canteenService.validCanteen(canteen, false);
        long canteenId = canteenUpdateRequest.getId();
        // 判断是否存在
        Canteen oldCanteen = canteenService.getById(canteenId);
        ThrowUtils.throwIf(oldCanteen == null, ErrorCode.NOT_FOUND_ERROR);
        boolean result = canteenService.updateById(canteen);
        return ResultUtils.success(result);
    }

    /**
     * 分页获取列表（仅管理员）
     *
     * @param canteenQueryRequest
     * @return
     */
    @PostMapping("/list/page")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<Canteen>> listCanteenByPage(@RequestBody CanteenQueryRequest canteenQueryRequest) {
        long current = canteenQueryRequest.getCurrent();
        long size = canteenQueryRequest.getPageSize();
        Page<Canteen> canteenPage = canteenService.page(new Page<>(current, size),
                canteenService.getQueryWrapper(canteenQueryRequest));
        return ResultUtils.success(canteenPage);
    }

    /**
     * 分页获取列表（封装类）
     *
     * @param canteenQueryRequest
     * @return
     */
    @PostMapping("/list/page/vo")
    public BaseResponse<Page<CanteenVO>> listCanteenVOByPage(@RequestBody CanteenQueryRequest canteenQueryRequest
                                                        ) {
        long current = canteenQueryRequest.getCurrent();
        long size = canteenQueryRequest.getPageSize();
        // 限制爬虫
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
        QueryWrapper<Canteen> queryWrapper = canteenService.getQueryWrapper(canteenQueryRequest);
        // 返回给前端的必须是status非空的
        queryWrapper.eq("status", StatusEnum.ENABLED.getValue());
        Page<Canteen> canteenPage = canteenService.page(new Page<>(current, size),queryWrapper
                );
        return ResultUtils.success(canteenService.getCanteenVOPage(canteenPage));
    }

    /**
     * 获取列表（封装类）（非分页）
     *
     * @param canteenQueryRequest 查询条件
     * @return
     */
    @PostMapping("/list/vo")
    public BaseResponse<List<CanteenVO>> listDishesVO(@RequestBody CanteenQueryRequest canteenQueryRequest) {
        // 创建查询条件
        QueryWrapper<Canteen> queryWrapper = canteenService.getQueryWrapper(canteenQueryRequest);

        // 只返回启用的
        queryWrapper.eq("status", StatusEnum.ENABLED.getValue());

        // 获取菜品列表
        List<Canteen> canteenList = canteenService.list(queryWrapper);

        // 转换为VO列表
        List<CanteenVO> canteenVOList = canteenService.getCanteenVOList(canteenList);

        return ResultUtils.success(canteenVOList);
    }

    @GetMapping("/get")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Canteen> getCanteenById(long id, HttpServletRequest request) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        // 查询数据库
        Canteen canteen = canteenService.getById(id);
        ThrowUtils.throwIf(canteen == null, ErrorCode.NOT_FOUND_ERROR);
        // 获取封装类
        return ResultUtils.success(canteen);
    }



    @GetMapping("/get/vo")
    public BaseResponse<CanteenVO> getCanteenVOById(long id, HttpServletRequest request) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        // 查询数据库
        Canteen canteen = canteenService.getById(id);
        ThrowUtils.throwIf(canteen == null, ErrorCode.NOT_FOUND_ERROR);
        return ResultUtils.success(CanteenVO.objToVo(canteen));
    }
    
    
    

}

