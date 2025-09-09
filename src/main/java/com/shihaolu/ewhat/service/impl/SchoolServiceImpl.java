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
import com.shihaolu.ewhat.model.dto.school.SchoolQueryRequest;
import com.shihaolu.ewhat.model.entity.Product;
import com.shihaolu.ewhat.model.entity.School;
import com.shihaolu.ewhat.model.entity.User;
import com.shihaolu.ewhat.model.enums.StatusEnum;
import com.shihaolu.ewhat.model.vo.ProductVO;
import com.shihaolu.ewhat.model.vo.SchoolVO;
import com.shihaolu.ewhat.service.UserService;
import com.shihaolu.ewhat.service.SchoolService;
import com.shihaolu.ewhat.mapper.SchoolMapper;
import com.shihaolu.ewhat.utils.SqlUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
* @author lushihao
* @description 针对表【school(学校表)】的数据库操作Service实现
* @createDate 2025-09-05 22:55:42
*/
@Service
public class SchoolServiceImpl extends ServiceImpl<SchoolMapper, School>
    implements SchoolService{

    @Resource
    private UserService userService;


    @Override
    public void deleteSchool(DeleteRequest deleteRequest, HttpServletRequest request) {
        // 1.权限校验
        ThrowUtils.throwIf(deleteRequest == null || deleteRequest.getId() <= 0, ErrorCode.PARAMS_ERROR);
        // 2.Huode
        User loginUser = userService.getLoginUser(request);
        // 只有管理员可以删除图片
        ThrowUtils.throwIf(!userService.isAdmin(loginUser), ErrorCode.NO_AUTH_ERROR);
        long schoolId = deleteRequest.getId();
        // 获取学校
        School school = this.getById(schoolId);
        // 学校不存在
        ThrowUtils.throwIf(school == null, ErrorCode.NOT_FOUND_ERROR);
        // 操作数据库
        boolean deleteResult  = this.removeById(schoolId);
        ThrowUtils.throwIf(!deleteResult, ErrorCode.OPERATION_ERROR);
    }

    @Override
    public void validSchool(School school, boolean add) {
        ThrowUtils.throwIf(school == null, ErrorCode.PARAMS_ERROR);
        // 从对象中取值
        String name = school.getName();
        String code = school.getCode();
        Integer status = school.getStatus();
        // 如果是添加 那学校名称和代码都必须非空
        if (add) {
            ThrowUtils.throwIf(StringUtils.isAnyBlank(name, code), ErrorCode.PARAMS_ERROR);
        }
        // 有参数则校验
        if (StringUtils.isNotBlank(name) && name.length() > 20) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "学校名称过长");
        }
        if (StringUtils.isNotBlank(code) && code.length() > 20) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "学校代码过长");
        }
        // 状态参数校验
        if (status != null) {
            // 检查状态值是否有效（0或1）
            if (!StatusEnum.isValidValue(status)) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "状态值无效");
            }
        }
    }

    @Override
    public QueryWrapper<School> getQueryWrapper(SchoolQueryRequest schoolQueryRequest) {
        QueryWrapper<School> queryWrapper = new QueryWrapper<>();
        if (schoolQueryRequest == null) {
            return queryWrapper;
        }
        Long id = schoolQueryRequest.getId();
        String name = schoolQueryRequest.getName();
        String code = schoolQueryRequest.getCode();
        Integer status = schoolQueryRequest.getStatus();
        String sortField = schoolQueryRequest.getSortField();
        String sortOrder = schoolQueryRequest.getSortOrder();
        // 拼接查询条件
        queryWrapper.like(StringUtils.isNotBlank(name), "name", name);
        queryWrapper.like(StringUtils.isNotBlank(code), "code", code);
        queryWrapper.eq(ObjectUtils.isNotEmpty(id), "id", id);
        queryWrapper.eq(ObjectUtils.isNotEmpty(status), "status", status);
        queryWrapper.orderBy(SqlUtils.validSortField(sortField), sortOrder.equals(CommonConstant.SORT_ORDER_ASC),
                sortField);
        return queryWrapper;
    }

    @Override
    public Page<SchoolVO> getSchoolVOPage(Page<School> schoolPage) {
        List<School> schoolList = schoolPage.getRecords();
        Page<SchoolVO>  schoolVOPage = new Page<>(schoolPage.getCurrent(), schoolPage.getSize(), schoolPage.getTotal());
        if (CollUtil.isEmpty(schoolList)) {
            return schoolVOPage;
        }
        // 对象列表 => 封装对象列表
        List<SchoolVO> schoolVOList = schoolList.stream().map(SchoolVO::objToVo).collect(Collectors.toList());
        schoolVOPage.setRecords(schoolVOList);
        return schoolVOPage;
    }

    @Override
    public List<SchoolVO> getSchoolVOList(List<School> schoolList) {
        if (schoolList == null || schoolList.isEmpty()) {
            return Collections.emptyList();
        }
        List<SchoolVO> list = new ArrayList<>(schoolList.size());
        for (School school : schoolList) {
            list.add(SchoolVO.objToVo(school));
        }
        return list;
    }

}




