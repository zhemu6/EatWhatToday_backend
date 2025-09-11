package com.shihaolu.ewhat.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shihaolu.ewhat.annotation.AuthCheck;
import com.shihaolu.ewhat.common.BaseResponse;
import com.shihaolu.ewhat.common.DeleteRequest;
import com.shihaolu.ewhat.common.ErrorCode;
import com.shihaolu.ewhat.common.ResultUtils;
import com.shihaolu.ewhat.constant.UserConstant;
import com.shihaolu.ewhat.exception.BusinessException;
import com.shihaolu.ewhat.exception.ThrowUtils;
import com.shihaolu.ewhat.model.dto.foodpost.FoodPostAddRequest;
import com.shihaolu.ewhat.model.dto.foodpost.FoodPostAuditRequest;
import com.shihaolu.ewhat.model.dto.foodpost.FoodPostQueryRequest;
import com.shihaolu.ewhat.model.entity.FoodPost;
import com.shihaolu.ewhat.model.entity.User;
import com.shihaolu.ewhat.model.vo.FoodPostVO;
import com.shihaolu.ewhat.service.FoodPostService;
import com.shihaolu.ewhat.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 美食动态接口
 * @author lushihao
 */
@RestController
@RequestMapping("/foodPost")
@Slf4j
public class FoodPostController {

    @Resource
    private FoodPostService foodPostService;

    @Resource
    private UserService userService;

    /**
     * 创建美食动态
     */
    @PostMapping("/add")
    public BaseResponse<Long> addFoodPost(@RequestBody FoodPostAddRequest foodPostAddRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(foodPostAddRequest == null, ErrorCode.PARAMS_ERROR);
        FoodPost foodPost = new FoodPost();
        BeanUtils.copyProperties(foodPostAddRequest, foodPost);
        
        // 参数校验
        foodPostService.validFoodPost(foodPost, true);
        
        User loginUser = userService.getLoginUser(request);
        foodPost.setUserId(loginUser.getId());
        
        // 将图片URL列表转换为JSON字符串
        if (foodPostAddRequest.getImageUrls() != null && !foodPostAddRequest.getImageUrls().isEmpty()) {
            // 这里需要使用JSON工具类转换，暂时用简单的字符串拼接
            StringBuilder imageUrlsJson = new StringBuilder("[");
            for (int i = 0; i < foodPostAddRequest.getImageUrls().size(); i++) {
                if (i > 0) {
                    imageUrlsJson.append(",");
                }
                imageUrlsJson.append("\"").append(foodPostAddRequest.getImageUrls().get(i)).append("\"");
            }
            imageUrlsJson.append("]");
            foodPost.setImageUrls(imageUrlsJson.toString());
        }
        
        boolean result = foodPostService.save(foodPost);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        
        long newFoodPostId = foodPost.getId();
        return ResultUtils.success(newFoodPostId);
    }

    /**
     * 删除美食动态
     */
    @PostMapping("/delete")
    public BaseResponse<Boolean> deleteFoodPost(@RequestBody DeleteRequest deleteRequest, HttpServletRequest request) {
        if (deleteRequest == null || deleteRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User user = userService.getLoginUser(request);
        long id = deleteRequest.getId();

        // 判断是否存在
        FoodPost oldFoodPost = foodPostService.getById(id);
        ThrowUtils.throwIf(oldFoodPost == null, ErrorCode.NOT_FOUND_ERROR);

        // 仅本人或管理员可删除
        if (!oldFoodPost.getUserId().equals(user.getId()) && !userService.isAdmin(request)) {
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        
        boolean b = foodPostService.removeById(id);
        return ResultUtils.success(b);
    }


    /**
     * 根据 id 获取美食动态（仅管理员）
     */
    @GetMapping("/get")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<FoodPost> getFoodPostById(long id, HttpServletRequest request) {
        if (id <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        FoodPost foodPost = foodPostService.getById(id);
        if (foodPost == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND_ERROR);
        }
        return ResultUtils.success(foodPost);
    }


    /**
     * 分页获取美食动态列表（仅管理员）
     */
    @PostMapping("/list/page")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<FoodPost>> listFoodPostByPage(@RequestBody FoodPostQueryRequest foodPostQueryRequest,
                                                           HttpServletRequest request) {
        long current = foodPostQueryRequest.getCurrent();
        long size = foodPostQueryRequest.getPageSize();
        Page<FoodPost> foodPostPage = foodPostService.page(new Page<>(current, size),
                foodPostService.getQueryWrapper(foodPostQueryRequest));
        return ResultUtils.success(foodPostPage);
    }

    /**
     * 分页获取美食动态列表（封装类）
     */
    @PostMapping("/list/page/vo")
    public BaseResponse<Page<FoodPostVO>> listFoodPostVOByPage(@RequestBody FoodPostQueryRequest foodPostQueryRequest,
                                                               HttpServletRequest request) {
        long current = foodPostQueryRequest.getCurrent();
        long size = foodPostQueryRequest.getPageSize();
        User loginUser = userService.getLoginUser(request);
        // 限制爬虫
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
        Page<FoodPost> foodPostPage = foodPostService.page(new Page<>(current, size),
                foodPostService.getQueryWrapper(foodPostQueryRequest));
        return ResultUtils.success(foodPostService.getFoodPostVOPage(foodPostPage, loginUser));
    }

    /**
     * 分页获取当前用户创建的美食动态列表
     */
    @PostMapping("/my/list/page/vo")
    public BaseResponse<Page<FoodPostVO>> listMyFoodPostVOByPage(@RequestBody FoodPostQueryRequest foodPostQueryRequest,
                                                                 HttpServletRequest request) {
        if (foodPostQueryRequest == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }

        User loginUser = userService.getLoginUser(request);
        foodPostQueryRequest.setUserId(loginUser.getId());
        long current = foodPostQueryRequest.getCurrent();
        long size = foodPostQueryRequest.getPageSize();
        // 限制爬虫
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
        Page<FoodPost> foodPostPage = foodPostService.page(new Page<>(current, size),
                foodPostService.getQueryWrapper(foodPostQueryRequest));
        return ResultUtils.success(foodPostService.getFoodPostVOPage(foodPostPage, loginUser));
    }

    /**
     * 审核美食动态
     */
    @PostMapping("/audit")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> auditFoodPost(@RequestBody FoodPostAuditRequest auditRequest, HttpServletRequest request) {
        if (auditRequest == null || auditRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        User loginUser = userService.getLoginUser(request);
        boolean result = foodPostService.auditFoodPost(auditRequest, loginUser);
        return ResultUtils.success(result);
    }
}