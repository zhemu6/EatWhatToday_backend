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
import com.shihaolu.ewhat.mapper.ProductMapper;
import com.shihaolu.ewhat.model.dto.product.ProductQueryRequest;
import com.shihaolu.ewhat.model.entity.Dishes;
import com.shihaolu.ewhat.model.entity.Product;
import com.shihaolu.ewhat.model.entity.User;
import com.shihaolu.ewhat.model.enums.StatusEnum;
import com.shihaolu.ewhat.model.vo.DishesVO;
import com.shihaolu.ewhat.model.vo.ProductVO;
import com.shihaolu.ewhat.service.ProductService;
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
* @description 针对表【product(商品表)】的数据库操作Service实现
* @createDate 2025-09-06 01:19:53
*/
@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product>
    implements ProductService {
    @Resource
    private UserServiceImpl userService;

    @Override
    public void validProduct(Product product, boolean add) {
        ThrowUtils.throwIf(product==null, ErrorCode.PARAMS_ERROR);

        String name = product.getName();
        String description = product.getDescription();
        String imageUrl = product.getImageUrl();
        Integer pointsRequired = product.getPointsRequired();
        Integer stockQuantity = product.getStockQuantity();
        Integer status = product.getStatus();
        if (add) {
            ThrowUtils.throwIf(pointsRequired == null, ErrorCode.PARAMS_ERROR, "兑换积分不能为空");
            ThrowUtils.throwIf(StringUtils.isAnyBlank(imageUrl,name), ErrorCode.PARAMS_ERROR, "产品名称和图片均不能为空");
        }
        // 有参数则进行长度校验
        if (StringUtils.isNotBlank(name) && name.length() > 64) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "产品名称过长");
        }
        if (StringUtils.isNotBlank(description) && description.length() > 500) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "产品描述过长");
        }
        if (StringUtils.isNotBlank(imageUrl) && imageUrl.length() > 255) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "图片地址");
        }
        if (pointsRequired != null && pointsRequired < 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "兑换积分不能为负数");
        }
        if (stockQuantity != null && stockQuantity < -1) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "库存数量不能为负数");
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
    public void deleteProduct(DeleteRequest deleteRequest, HttpServletRequest request) {
        // 1.权限校验
        ThrowUtils.throwIf(deleteRequest == null || deleteRequest.getId() <= 0, ErrorCode.PARAMS_ERROR);
        // 2.获得登陆用户
        User loginUser = userService.getLoginUser(request);
        // 只有管理员可以删除产品
        ThrowUtils.throwIf(!userService.isAdmin(loginUser), ErrorCode.NO_AUTH_ERROR);
        long productId = deleteRequest.getId();
        // 获取产品
        Product product = this.getById(productId);
        // 产品不存在
        ThrowUtils.throwIf(product == null, ErrorCode.NOT_FOUND_ERROR);
        // 操作数据库
        boolean deleteResult  = this.removeById(productId);
        ThrowUtils.throwIf(!deleteResult, ErrorCode.OPERATION_ERROR);
    }

    @Override
    public QueryWrapper<Product> getQueryWrapper(ProductQueryRequest productQueryRequest) {
        QueryWrapper<Product> queryWrapper = new QueryWrapper<>();
        if (productQueryRequest == null) {
            return queryWrapper;
        }

        Long id = productQueryRequest.getId();
        
        String name = productQueryRequest.getName();
        String description = productQueryRequest.getDescription();
        Integer pointsRequired = productQueryRequest.getPointsRequired();
        Integer stockQuantity = productQueryRequest.getStockQuantity();
        
        Integer status = productQueryRequest.getStatus();
        String sortField = productQueryRequest.getSortField();
        String sortOrder = productQueryRequest.getSortOrder();
        
        // 拼接查询条件
        queryWrapper.eq(ObjectUtils.isNotEmpty(id), "id", id);
        queryWrapper.eq(ObjectUtils.isNotEmpty(pointsRequired), "pointsRequired", pointsRequired);
        queryWrapper.eq(ObjectUtils.isNotEmpty(stockQuantity), "stockQuantity", stockQuantity);
        queryWrapper.like(StringUtils.isNotBlank(name), "name", name);
        queryWrapper.like(StringUtils.isNotBlank(description), "description", description);

        queryWrapper.eq(ObjectUtils.isNotEmpty(status), "status", status);
        queryWrapper.orderBy(SqlUtils.validSortField(sortField), sortOrder.equals(CommonConstant.SORT_ORDER_ASC),
                sortField);
        return queryWrapper;
    }

    @Override
    public Page<ProductVO> getProductVOPage(Page<Product> productPage) {
        List<Product> productList = productPage.getRecords();
        Page<ProductVO>  productVOPage = new Page<>(productPage.getCurrent(), productPage.getSize(), productPage.getTotal());
        if (CollUtil.isEmpty(productList)) {
            return productVOPage;
        }
        // 对象列表 => 封装对象列表
        List<ProductVO> productVOList = productList.stream().map(ProductVO::objToVo).collect(Collectors.toList());
        productVOPage.setRecords(productVOList);
        return productVOPage;
    }

    @Override
    public List<ProductVO> getProductVOList(List<Product> productList) {
        if (productList == null || productList.isEmpty()) {
            return Collections.emptyList();
        }
        List<ProductVO> list = new ArrayList<>(productList.size());
        for (Product product : productList) {
            list.add(ProductVO.objToVo(product));
        }
        return list;
    }

}




