package com.shihaolu.ewhat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shihaolu.ewhat.common.ErrorCode;
import com.shihaolu.ewhat.constant.CommonConstant;
import com.shihaolu.ewhat.exception.BusinessException;
import com.shihaolu.ewhat.exception.ThrowUtils;
import com.shihaolu.ewhat.mapper.*;
import com.shihaolu.ewhat.model.dto.foodpost.FoodPostAuditRequest;
import com.shihaolu.ewhat.model.dto.foodpost.FoodPostQueryRequest;
import com.shihaolu.ewhat.model.entity.*;
import com.shihaolu.ewhat.model.enums.AuditStatusEnum;
import com.shihaolu.ewhat.model.vo.FoodPostVO;
import com.shihaolu.ewhat.model.vo.UserVO;
import com.shihaolu.ewhat.model.vo.DishesVO;
import com.shihaolu.ewhat.model.vo.CanteenVO;
import com.shihaolu.ewhat.service.ExchangeOrderService;
import com.shihaolu.ewhat.service.FoodPostService;
import com.shihaolu.ewhat.service.UserService;
import com.shihaolu.ewhat.utils.SqlUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 美食动态服务实现
 * @author lushihao
 */
@Service
@Slf4j
public class FoodPostServiceImpl  extends ServiceImpl<FoodPostMapper, FoodPost>
        implements FoodPostService {

    @Resource
    private FoodPostMapper foodPostMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private DishesMapper dishesMapper;

    @Resource
    private CanteenMapper canteenMapper;

    @Resource
    private PostLikeMapper postLikeMapper;

    @Resource
    private PostFavoriteMapper postFavoriteMapper;

    @Resource
    private UserService userService;


    /**
     * 校验美食动态
     *
     * @param foodPost
     * @param add
     */
    @Override
    public void validFoodPost(FoodPost foodPost, boolean add) {
        if (foodPost == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        String title = foodPost.getTitle();
        String content = foodPost.getContent();
        Long dishesId = foodPost.getDishesId();
        Long canteenId = foodPost.getCanteenId();
        Integer rating = foodPost.getRating();

        // 创建时，参数不能为空
        if (add) {
            ThrowUtils.throwIf(StringUtils.isAnyBlank(title, content), ErrorCode.PARAMS_ERROR);
            ThrowUtils.throwIf(canteenId == null || canteenId <= 0, ErrorCode.PARAMS_ERROR);
            ThrowUtils.throwIf(rating == null || rating < 1 || rating > 5, ErrorCode.PARAMS_ERROR);
        }
        // 有参数则校验
        if (StringUtils.isNotBlank(title) && title.length() > 100) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "标题过长");
        }
        if (StringUtils.isNotBlank(content) && content.length() > 8192) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "内容过长");
        }
        if (rating != null && (rating < 1 || rating > 5)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "评分必须在1-5之间");
        }

        // 校验菜品是否存在
        if (dishesId != null && dishesId > 0) {
            Dishes dishes = dishesMapper.selectById(dishesId);
            ThrowUtils.throwIf(dishes == null, ErrorCode.PARAMS_ERROR, "菜品不存在");
        }

        // 校验食堂是否存在
        if (canteenId != null && canteenId > 0) {
            Canteen canteen = canteenMapper.selectById(canteenId);
            ThrowUtils.throwIf(canteen == null, ErrorCode.PARAMS_ERROR, "食堂不存在");
        }
    }

    @Override
    public QueryWrapper<FoodPost> getQueryWrapper(FoodPostQueryRequest foodPostQueryRequest) {
        QueryWrapper<FoodPost> queryWrapper = new QueryWrapper<>();
        if (foodPostQueryRequest == null) {
            return queryWrapper;
        }

        String searchText = foodPostQueryRequest.getSearchText();
        String sortField = foodPostQueryRequest.getSortField();
        String sortOrder = foodPostQueryRequest.getSortOrder();
        Long id = foodPostQueryRequest.getId();
        String title = foodPostQueryRequest.getTitle();
        String content = foodPostQueryRequest.getContent();
        Long userId = foodPostQueryRequest.getUserId();
        Long dishesId = foodPostQueryRequest.getDishesId();
        Long canteenId = foodPostQueryRequest.getCanteenId();
        Integer auditStatus = foodPostQueryRequest.getAuditStatus();

        // 拼接查询条件
        if (StringUtils.isNotBlank(searchText)) {
            queryWrapper.and(qw -> qw.like("title", searchText).or().like("content", searchText));
        }
        queryWrapper.like(StringUtils.isNotBlank(title), "title", title);
        queryWrapper.like(StringUtils.isNotBlank(content), "content", content);
        queryWrapper.eq(ObjectUtils.isNotEmpty(id), "id", id);
        queryWrapper.eq(ObjectUtils.isNotEmpty(userId), "userId", userId);
        queryWrapper.eq(ObjectUtils.isNotEmpty(dishesId), "dishesId", dishesId);
        queryWrapper.eq(ObjectUtils.isNotEmpty(canteenId), "canteenId", canteenId);
        queryWrapper.eq(ObjectUtils.isNotEmpty(auditStatus), "auditStatus", auditStatus);
        queryWrapper.eq("isDelete", false);
        queryWrapper.orderBy(SqlUtils.validSortField(sortField), sortOrder.equals(CommonConstant.SORT_ORDER_ASC),
                sortField);
        return queryWrapper;
    }

    @Override
    public Page<FoodPostVO> getFoodPostVOPage(Page<FoodPost> foodPostPage, User loginUser) {
        List<FoodPost> foodPostList = foodPostPage.getRecords();
        Page<FoodPostVO> foodPostVOPage = new Page<>(foodPostPage.getCurrent(), foodPostPage.getSize(), foodPostPage.getTotal());
        if (foodPostList.isEmpty()) {
            return foodPostVOPage;
        }

        // 1. 关联查询用户信息
        Set<Long> userIdSet = foodPostList.stream().map(FoodPost::getUserId).collect(Collectors.toSet());
        Map<Long, List<User>> userIdUserListMap = userMapper.selectBatchIds(userIdSet).stream()
                .collect(Collectors.groupingBy(User::getId));

        // 2. 关联查询菜品信息
        Set<Long> dishesIdSet = foodPostList.stream().map(FoodPost::getDishesId).collect(Collectors.toSet());
        Map<Long, List<Dishes>> dishesIdListMap = dishesMapper.selectBatchIds(dishesIdSet).stream()
                .collect(Collectors.groupingBy(Dishes::getId));

        // 3. 关联查询食堂信息
        Set<Long> canteenIdSet = foodPostList.stream().map(FoodPost::getCanteenId).collect(Collectors.toSet());
        Map<Long, List<Canteen>> canteenIdListMap = canteenMapper.selectBatchIds(canteenIdSet).stream()
                .collect(Collectors.groupingBy(Canteen::getId));

        // 4. 查询当前用户的点赞和收藏状态（如果用户已登录）
        Set<Long> postIdSet = foodPostList.stream().map(FoodPost::getId).collect(Collectors.toSet());
        Set<Long> likedPostIds = new HashSet<>();
        Set<Long> favoritedPostIds = new HashSet<>();
        
        if (loginUser != null) {
            // 查询用户点赞的动态
            QueryWrapper<PostLike> likeQueryWrapper = new QueryWrapper<>();
            likeQueryWrapper.eq("userId", loginUser.getId());
            likeQueryWrapper.in("postId", postIdSet);
            List<PostLike> likeList = postLikeMapper.selectList(likeQueryWrapper);
            likedPostIds = likeList.stream().map(PostLike::getPostId).collect(Collectors.toSet());

            // 查询用户收藏的动态
            QueryWrapper<PostFavorite> favoriteQueryWrapper = new QueryWrapper<>();
            favoriteQueryWrapper.eq("userId", loginUser.getId());
            favoriteQueryWrapper.in("postId", postIdSet);
            List<PostFavorite> favoriteList = postFavoriteMapper.selectList(favoriteQueryWrapper);
            favoritedPostIds = favoriteList.stream().map(PostFavorite::getPostId).collect(Collectors.toSet());
        }

        // 填充信息
        final Set<Long> finalLikedPostIds = likedPostIds;
        final Set<Long> finalFavoritedPostIds = favoritedPostIds;
        
        List<FoodPostVO> foodPostVOList = foodPostList.stream().map(foodPost -> {
            FoodPostVO foodPostVO = FoodPostVO.objToVo(foodPost);
            
            // 设置用户信息
            Long userId = foodPost.getUserId();
            User user = null;
            if (userIdUserListMap.containsKey(userId)) {
                user = userIdUserListMap.get(userId).get(0);
            }
            foodPostVO.setUser(userService.getUserVO(user));

            // 设置菜品信息
            Long dishesId = foodPost.getDishesId();
            if (dishesIdListMap.containsKey(dishesId)) {
                Dishes dishes = dishesIdListMap.get(dishesId).get(0);
                foodPostVO.setDishes(DishesVO.objToVo(dishes));
            }

            // 设置食堂信息
            Long canteenId = foodPost.getCanteenId();
            if (canteenIdListMap.containsKey(canteenId)) {
                Canteen canteen = canteenIdListMap.get(canteenId).get(0);
                foodPostVO.setCanteen(CanteenVO.objToVo(canteen));
            }

            // 设置用户交互状态
            foodPostVO.setHasLiked(finalLikedPostIds.contains(foodPost.getId()));
            foodPostVO.setHasFavorited(finalFavoritedPostIds.contains(foodPost.getId()));

            return foodPostVO;
        }).collect(Collectors.toList());

        foodPostVOPage.setRecords(foodPostVOList);
        return foodPostVOPage;
    }

    /***
     * 审核帖子
     * @param auditRequest
     * @param loginUser
     * @return
     */
    @Override
    public boolean auditFoodPost(FoodPostAuditRequest auditRequest, User loginUser) {
        Long id = auditRequest.getId();
        Integer auditStatus = auditRequest.getAuditStatus();
        String auditRemark = auditRequest.getAuditRemark();

        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        ThrowUtils.throwIf(loginUser == null, ErrorCode.NOT_LOGIN_ERROR);
        ThrowUtils.throwIf(!userService.isAdmin(loginUser), ErrorCode.NO_AUTH_ERROR);

        // 判断是否存在
        FoodPost oldFoodPost = foodPostMapper.selectById(id);
        ThrowUtils.throwIf(oldFoodPost == null, ErrorCode.NOT_FOUND_ERROR);

        // 校验审核状态
        AuditStatusEnum auditStatusEnum = AuditStatusEnum.getEnumByValue(auditStatus);
        ThrowUtils.throwIf(auditStatusEnum == null, ErrorCode.PARAMS_ERROR);

        // 更新审核状态
        FoodPost updateFoodPost = new FoodPost();
        updateFoodPost.setId(id);
        updateFoodPost.setAuditStatus(auditStatus);
        updateFoodPost.setAuditRemark(auditRemark);

        boolean result = foodPostMapper.updateById(updateFoodPost) > 0;
        return result;
    }






}