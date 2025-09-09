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
import com.shihaolu.ewhat.model.dto.dishes.DishesQueryRequest;
import com.shihaolu.ewhat.model.dto.product.ProductAddRequest;
import com.shihaolu.ewhat.model.dto.product.ProductQueryRequest;
import com.shihaolu.ewhat.model.dto.product.ProductUpdateRequest;
import com.shihaolu.ewhat.model.entity.Dishes;
import com.shihaolu.ewhat.model.entity.Product;
import com.shihaolu.ewhat.model.entity.User;
import com.shihaolu.ewhat.model.enums.StatusEnum;
import com.shihaolu.ewhat.model.vo.DishesVO;
import com.shihaolu.ewhat.model.vo.ProductVO;
import com.shihaolu.ewhat.service.ProductService;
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
@RequestMapping("/product")
@Slf4j
public class ProductController {

    @Resource
    private ProductService productService;

    @Resource
    private UserService userService;

    /**
     * 添加产品
     *
     * @param productAddRequest
     * @param request
     * @return
     */
    @PostMapping("/add")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Long> addProduct(@RequestBody ProductAddRequest productAddRequest, HttpServletRequest request) {
        ThrowUtils.throwIf(productAddRequest == null, ErrorCode.PARAMS_ERROR);
        // 2.Huode
        User loginUser = userService.getLoginUser(request);
        // 只有管理员可以添加产品
        ThrowUtils.throwIf(!userService.isAdmin(loginUser), ErrorCode.NO_AUTH_ERROR);
        // 创建产品
        Product product = new Product();
        BeanUtils.copyProperties(productAddRequest, product);
        productService.validProduct(product, true);
        boolean result = productService.save(product);
        ThrowUtils.throwIf(!result, ErrorCode.OPERATION_ERROR);
        return ResultUtils.success(product.getId());
    }


    /**
     * 删除产品
     *
     * @param deleteRequest
     * @param request
     * @return
     */
    @PostMapping("/delete")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> deleteProduct(@RequestBody DeleteRequest deleteRequest, HttpServletRequest request) {
        productService.deleteProduct(deleteRequest, request);
        return ResultUtils.success(true);
    }


    /**
     * 更新（仅管理员）
     *
     * @param productUpdateRequest
     * @return
     */
    @PostMapping("/update")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> updateProduct(@RequestBody ProductUpdateRequest productUpdateRequest) {
        if (productUpdateRequest == null || productUpdateRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Product product = new Product();
        BeanUtils.copyProperties(productUpdateRequest, product);
        // 校验product的参数
        // 参数校验 add取false
        productService.validProduct(product, false);
        long productId = productUpdateRequest.getId();
        // 判断是否存在
        Product oldProduct = productService.getById(productId);
        ThrowUtils.throwIf(oldProduct == null, ErrorCode.NOT_FOUND_ERROR);
        boolean result = productService.updateById(product);
        return ResultUtils.success(result);
    }

    /**
     * 分页获取列表（仅管理员）
     *
     * @param productQueryRequest
     * @return
     */
    @PostMapping("/list/page")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<Product>> listProductByPage(@RequestBody ProductQueryRequest productQueryRequest) {
        long current = productQueryRequest.getCurrent();
        long size = productQueryRequest.getPageSize();
        Page<Product> productPage = productService.page(new Page<>(current, size),
                productService.getQueryWrapper(productQueryRequest));
        return ResultUtils.success(productPage);
    }

    /**
     * 分页获取列表（封装类）
     *
     * @param productQueryRequest
     * @return
     */
    @PostMapping("/list/page/vo")
    public BaseResponse<Page<ProductVO>> listProductVOByPage(@RequestBody ProductQueryRequest productQueryRequest
    ) {
        long current = productQueryRequest.getCurrent();
        long size = productQueryRequest.getPageSize();
        // 限制爬虫
        ThrowUtils.throwIf(size > 20, ErrorCode.PARAMS_ERROR);
        QueryWrapper<Product> queryWrapper = productService.getQueryWrapper(productQueryRequest);
        // 返回给前端的必须是status非空的
        queryWrapper.eq("status", StatusEnum.ENABLED.getValue());
        Page<Product> productPage = productService.page(new Page<>(current, size), queryWrapper
        );
        return ResultUtils.success(productService.getProductVOPage(productPage));
    }


    /**
     * 获取列表（非分页）
     *
     * @param productQueryRequest 查询条件
     * @return 菜品列表
     */
    @PostMapping("/list/vo")
    public BaseResponse<List<ProductVO>> listProductVO(@RequestBody ProductQueryRequest productQueryRequest) {
        // 创建查询条件
        QueryWrapper<Product> queryWrapper = productService.getQueryWrapper(productQueryRequest);

        // 只返回启用的菜品
        queryWrapper.eq("status", StatusEnum.ENABLED.getValue());

        // 获取菜品列表
        List<Product> productList = productService.list(queryWrapper);

        // 转换为VO列表
        List<ProductVO> productVOList = productService.getProductVOList(productList);

        return ResultUtils.success(productVOList);
    }


    @GetMapping("/get")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Product> getProductById(long id, HttpServletRequest request) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        // 查询数据库
        Product product = productService.getById(id);
        ThrowUtils.throwIf(product == null, ErrorCode.NOT_FOUND_ERROR);
        // 获取封装类
        return ResultUtils.success(product);
    }


    @GetMapping("/get/vo")
    public BaseResponse<ProductVO> getProductVOById(long id, HttpServletRequest request) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        // 查询数据库
        Product product = productService.getById(id);
        ThrowUtils.throwIf(product == null, ErrorCode.NOT_FOUND_ERROR);
        return ResultUtils.success(ProductVO.objToVo(product));
    }


}

