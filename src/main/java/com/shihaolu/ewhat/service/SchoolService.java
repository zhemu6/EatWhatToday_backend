package com.shihaolu.ewhat.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shihaolu.ewhat.common.DeleteRequest;
import com.shihaolu.ewhat.model.dto.school.SchoolQueryRequest;
import com.shihaolu.ewhat.model.entity.School;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shihaolu.ewhat.model.vo.SchoolVO;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
* @author lushihao
* @description 针对表【school(学校表)】的数据库操作Service
* @createDate 2025-09-05 22:55:42
*/
public interface SchoolService extends IService<School> {


    void deleteSchool(DeleteRequest deleteRequest, HttpServletRequest request);

    void validSchool(School school, boolean add);

    QueryWrapper<School> getQueryWrapper(SchoolQueryRequest schoolQueryRequest);

    Page<SchoolVO> getSchoolVOPage(Page<School> schoolPage);

    List<SchoolVO> getSchoolVOList(List<School> schoolList);
}
