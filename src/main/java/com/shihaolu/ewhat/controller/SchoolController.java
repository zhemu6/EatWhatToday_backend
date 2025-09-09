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
import com.shihaolu.ewhat.model.dto.product.ProductQueryRequest;
import com.shihaolu.ewhat.model.dto.school.SchoolAddRequest;
import com.shihaolu.ewhat.model.dto.school.SchoolQueryRequest;
import com.shihaolu.ewhat.model.dto.school.SchoolUpdateRequest;
import com.shihaolu.ewhat.model.entity.Product;
import com.shihaolu.ewhat.model.entity.School;
import com.shihaolu.ewhat.model.entity.User;
import com.shihaolu.ewhat.model.enums.StatusEnum;
import com.shihaolu.ewhat.model.vo.ProductVO;
import com.shihaolu.ewhat.model.vo.SchoolVO;
import com.shihaolu.ewhat.service.UserService;
import com.shihaolu.ewhat.service.SchoolService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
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
@RequestMapping("/school")
@Slf4j
public class SchoolController {

    @Resource
    private SchoolService schoolService;

    @Resource
    private UserService userService;

    /**
     * 添加学校
     *
     * @param schoolAddRequest
     * @param request
     * @return
     */
    @PostMapping("/add")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Long> addSchool(@RequestBody SchoolAddRequest schoolAddRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(schoolAddRequest==null,ErrorCode.PARAMS_ERROR);
        // 2.Huode
        User loginUser = userService.getLoginUser(request);
        // 只有管理员可以添加图片
        ThrowUtils.throwIf(!userService.isAdmin(loginUser), ErrorCode.NO_AUTH_ERROR);
        // 创建学校
        School school = new School();
        BeanUtils.copyProperties(schoolAddRequest, school);
        schoolService.validSchool(school, true);
        boolean result = schoolService.save(school);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(school.getId());
    }


    /**
     * 删除学校
     *
     * @param deleteRequest
     * @param request
     * @return
     */
    @PostMapping("/delete")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> deleteSchool(@RequestBody DeleteRequest deleteRequest, HttpServletRequest request) {
        schoolService.deleteSchool(deleteRequest, request);
        return ResultUtils.success(true);
    }



    /**
     * 更新（仅管理员）
     *
     * @param schoolUpdateRequest
     * @return
     */
    @PostMapping("/update")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> updateSchool(@RequestBody SchoolUpdateRequest schoolUpdateRequest) {
        if (schoolUpdateRequest == null || schoolUpdateRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        School school = new School();
        BeanUtils.copyProperties(schoolUpdateRequest, school);
        // 校验school的参数
        // 参数校验 add取false
        schoolService.validSchool(school, false);
        long schoolId = schoolUpdateRequest.getId();
        // 判断是否存在
        School oldSchool = schoolService.getById(schoolId);
        ThrowUtils.throwIf(oldSchool == null, ErrorCode.NOT_FOUND_ERROR);
        boolean result = schoolService.updateById(school);
        return ResultUtils.success(result);
    }

    /**
     * 分页获取列表（仅管理员）
     *
     * @param schoolQueryRequest
     * @return
     */
    @PostMapping("/list/page")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<School>> listSchoolByPage(@RequestBody SchoolQueryRequest schoolQueryRequest) {
        long current = schoolQueryRequest.getCurrent();
        long size = schoolQueryRequest.getPageSize();
        Page<School> schoolPage = schoolService.page(new Page<>(current, size),
                schoolService.getQueryWrapper(schoolQueryRequest));
        return ResultUtils.success(schoolPage);
    }

    /**
     * 分页获取列表（封装类）
     *
     * @param schoolQueryRequest
     * @return
     */
    @PostMapping("/list/page/vo")
    public BaseResponse<Page<SchoolVO>> listSchoolVOByPage(@RequestBody SchoolQueryRequest schoolQueryRequest
                                                        ) {
        long current = schoolQueryRequest.getCurrent();
        long size = schoolQueryRequest.getPageSize();
        // 限制爬虫
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
        QueryWrapper<School> queryWrapper = schoolService.getQueryWrapper(schoolQueryRequest);
        // 返回给前端的必须是status非空的
        queryWrapper.eq("status", StatusEnum.ENABLED.getValue());
        Page<School> schoolPage = schoolService.page(new Page<>(current, size),queryWrapper
                );
        return ResultUtils.success(schoolService.getSchoolVOPage(schoolPage));
    }

    /**
     * 获取菜品列表（非分页）
     *
     * @param schoolQueryRequest 查询条件
     * @return 菜品列表
     */
    @PostMapping("/list/vo")
    public BaseResponse<List<SchoolVO>> listSchoolVO(@RequestBody SchoolQueryRequest schoolQueryRequest) {
        // 创建查询条件
        QueryWrapper<School> queryWrapper = schoolService.getQueryWrapper(schoolQueryRequest);

        // 只返回启用的菜品
        queryWrapper.eq("status", StatusEnum.ENABLED.getValue());

        // 获取菜品列表
        List<School> schoolList = schoolService.list(queryWrapper);

        // 转换为VO列表
        List<SchoolVO> schoolVOList = schoolService.getSchoolVOList(schoolList);

        return ResultUtils.success(schoolVOList);
    }

    

    @GetMapping("/get")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<School> getSchoolById(long id, HttpServletRequest request) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        // 查询数据库
        School school = schoolService.getById(id);
        ThrowUtils.throwIf(school == null, ErrorCode.NOT_FOUND_ERROR);
        // 获取封装类
        return ResultUtils.success(school);
    }



    @GetMapping("/get/vo")
    public BaseResponse<SchoolVO> getSchoolVOById(long id, HttpServletRequest request) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        // 查询数据库
        School school = schoolService.getById(id);
        ThrowUtils.throwIf(school == null, ErrorCode.NOT_FOUND_ERROR);
        return ResultUtils.success(SchoolVO.objToVo(school));
    }




}

