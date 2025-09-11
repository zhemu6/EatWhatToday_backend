package com.shihaolu.ewhat.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shihaolu.ewhat.model.dto.foodpost.FoodPostAuditRequest;
import com.shihaolu.ewhat.model.dto.foodpost.FoodPostQueryRequest;
import com.shihaolu.ewhat.model.entity.FoodPost;
import com.shihaolu.ewhat.model.entity.User;
import com.shihaolu.ewhat.model.vo.FoodPostVO;

import javax.servlet.http.HttpServletRequest;

/**
 * 美食动态服务
 * @author lushihao
 */
public interface FoodPostService extends IService<FoodPost> {


    void validFoodPost(FoodPost foodPost, boolean b);

    Wrapper<FoodPost> getQueryWrapper(FoodPostQueryRequest foodPostQueryRequest);

    Page<FoodPostVO> getFoodPostVOPage(Page<FoodPost> foodPostPage, User loginUser);

    boolean auditFoodPost(FoodPostAuditRequest auditRequest, User loginUser);
}