package com.shihaolu.ewhat.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shihaolu.ewhat.common.DeleteRequest;
import com.shihaolu.ewhat.model.dto.canteen.CanteenQueryRequest;
import com.shihaolu.ewhat.model.entity.Canteen;
import com.shihaolu.ewhat.model.vo.CanteenVO;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
* @author lushihao
* @description 针对表【canteen(食堂表)】的数据库操作Service
* @createDate 2025-09-06 00:18:21
*/
public interface CanteenService extends IService<Canteen> {

    void validCanteen(Canteen canteen, boolean b);

    void deleteCanteen(DeleteRequest deleteRequest, HttpServletRequest request);

    QueryWrapper<Canteen> getQueryWrapper(CanteenQueryRequest canteenQueryRequest);

    Page<CanteenVO> getCanteenVOPage(Page<Canteen> canteenPage);

    List<CanteenVO> getCanteenVOList(List<Canteen> canteenList);
}
