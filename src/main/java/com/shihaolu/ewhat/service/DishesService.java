package com.shihaolu.ewhat.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shihaolu.ewhat.common.DeleteRequest;
import com.shihaolu.ewhat.model.dto.dishes.DishesQueryRequest;
import com.shihaolu.ewhat.model.entity.Dishes;
import com.shihaolu.ewhat.model.vo.DishesVO;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
* @author lushihao
* @description 针对表【dishes(菜品表)】的数据库操作Service
* @createDate 2025-09-06 00:15:37
*/
public interface DishesService extends IService<Dishes> {

    void validDishes(Dishes dishes, boolean b);

    void deleteDishes(DeleteRequest deleteRequest, HttpServletRequest request);

    QueryWrapper<Dishes> getQueryWrapper(DishesQueryRequest dishesQueryRequest);

    Page<DishesVO> getDishesVOPage(Page<Dishes> dishesPage);

    List<DishesVO> getDishesVOList(List<Dishes> dishesList);
}
