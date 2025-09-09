package com.shihaolu.ewhat.controller;

import co.elastic.clients.elasticsearch.sql.QueryRequest;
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
import com.shihaolu.ewhat.model.dto.exchangeorder.ExchangeOrderAddRequest;
import com.shihaolu.ewhat.model.dto.exchangeorder.ExchangeOrderQueryRequest;
import com.shihaolu.ewhat.model.dto.exchangeorder.ExchangeOrderUpdateRequest;
import com.shihaolu.ewhat.model.dto.school.SchoolQueryRequest;
import com.shihaolu.ewhat.model.entity.*;
import com.shihaolu.ewhat.model.enums.ExchangeOrderStatusEnum;
import com.shihaolu.ewhat.model.vo.DishesVO;
import com.shihaolu.ewhat.model.vo.ExchangeOrderVO;
import com.shihaolu.ewhat.model.vo.ProductVO;
import com.shihaolu.ewhat.service.ExchangeOrderService;
import com.shihaolu.ewhat.service.ProductService;
import com.shihaolu.ewhat.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author: lushihao
 * @version: 1.0
 * create:   2025-09-06   3:07
 */
@RestController
@RequestMapping("/exchange")
@Slf4j
public class ExchangeOrderController {

    @Resource
    private ExchangeOrderService exchangeOrderService;

    @Resource
    private UserService userService;
    @Resource
    private ProductService productService;

    /**
     * 创建兑换订单
     */
    @PostMapping("/order/add")
    public BaseResponse<Long> addExchangeOrder(@RequestBody ExchangeOrderAddRequest exchangeOrderAddRequest,
                                               HttpServletRequest request) {
        ThrowUtils.throwIf(exchangeOrderAddRequest == null, ErrorCode.PARAMS_ERROR);
        User loginUser = userService.getLoginUser(request);
        ThrowUtils.throwIf(loginUser == null, ErrorCode.NOT_LOGIN_ERROR);
        // 创建订单
        Long orderId = exchangeOrderService.createOrder(
                loginUser, exchangeOrderAddRequest
        );

        return ResultUtils.success(orderId);
    }

    /**
     * 取消订单
     */
    @PostMapping("/order/cancel")
    public BaseResponse<Boolean> cancelExchangeOrder(@RequestBody DeleteRequest deleteRequest,
                                                     HttpServletRequest request) {
        ThrowUtils.throwIf(deleteRequest == null || deleteRequest.getId() <= 0, ErrorCode.PARAMS_ERROR);

        User loginUser = userService.getLoginUser(request);
        ThrowUtils.throwIf(loginUser == null, ErrorCode.NOT_LOGIN_ERROR);

        boolean result = exchangeOrderService.cancelOrder(deleteRequest.getId(), loginUser.getId());
        return ResultUtils.success(result);
    }

    /**
     * 更新订单状态（管理员）
     */
    @PostMapping("/order/update")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Boolean> updateExchangeOrder(@RequestBody ExchangeOrderUpdateRequest exchangeOrderUpdateRequest) {
        if (exchangeOrderUpdateRequest == null || exchangeOrderUpdateRequest.getId() <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }
        Long id = exchangeOrderUpdateRequest.getId();
        ExchangeOrder order = exchangeOrderService.getById(id);
        ThrowUtils.throwIf(order == null, ErrorCode.NOT_FOUND_ERROR, "订单不存在");

        boolean result = exchangeOrderService.processOrder(
                exchangeOrderUpdateRequest.getId(),
                exchangeOrderUpdateRequest.getStatus()
        );
        return ResultUtils.success(result);
    }

    /**
     * 分页获取列表（仅管理员）
     * @param exchangeOrderQueryRequest
     * @return
     */
    @PostMapping("/order/list/page")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<Page<ExchangeOrder>> listExchangeOrderByPage(@RequestBody ExchangeOrderQueryRequest exchangeOrderQueryRequest) {
        long current = exchangeOrderQueryRequest.getCurrent();
        long size = exchangeOrderQueryRequest.getPageSize();
        Page<ExchangeOrder> exchangeOrderPage = exchangeOrderService.page(new Page<>(current, size),
                exchangeOrderService.getQueryWrapper(exchangeOrderQueryRequest));
        return ResultUtils.success(exchangeOrderPage);
    }


    /**
     * 获取我的订单列表（根据订单状态）
     */
    @PostMapping("/order/my/list")
    public BaseResponse<List<ExchangeOrderVO>> listMyExchangeOrders(
            @RequestParam(required = false) Integer status,
            HttpServletRequest request) {

        User loginUser = userService.getLoginUser(request);
        ThrowUtils.throwIf(loginUser == null, ErrorCode.NOT_LOGIN_ERROR);

        QueryWrapper<ExchangeOrder> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userId", loginUser.getId());

        // 添加状态筛选条件
        if (status != null) {
            queryWrapper.eq("status", status);
        }

        queryWrapper.orderByDesc("createTime");

        List<ExchangeOrder> orders = exchangeOrderService.list(queryWrapper);

        // 提取所有商品ID
        Set<Long> productIds = orders.stream()
                .map(ExchangeOrder::getProductId)
                .collect(Collectors.toSet());

        // 批量查询商品信息
        Map<Long, ProductVO> productVOMap;
        if (!productIds.isEmpty()) {
            List<Product> products = productService.listByIds(productIds);
            productVOMap = products.stream()
                    .map(product -> {
                        ProductVO productVO = new ProductVO();
                        BeanUtils.copyProperties(product, productVO);
                        return productVO;
                    })
                    .collect(Collectors.toMap(ProductVO::getId, Function.identity()));
        } else {
            productVOMap = new HashMap<>();
        }

        List<ExchangeOrderVO> orderVOS = orders.stream().map(order -> {
            ExchangeOrderVO orderVO = new ExchangeOrderVO();
            BeanUtils.copyProperties(order, orderVO);

            // 设置商品信息
            if (order.getProductId() != null) {
                orderVO.setProduct(productVOMap.get(order.getProductId()));
            }

            // 设置状态文本
            ExchangeOrderStatusEnum statusEnum = ExchangeOrderStatusEnum.getEnumByValue(order.getStatus());
            if (statusEnum != null) {
                orderVO.setStatusText(statusEnum.getText());
            }

            return orderVO;
        }).collect(Collectors.toList());

        return ResultUtils.success(orderVOS);
    }

    @GetMapping("/get")
    @AuthCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<ExchangeOrder> getExchangeOrderById(long id, HttpServletRequest request) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);
        // 查询数据库
        ExchangeOrder exchangeOrder = exchangeOrderService.getById(id);
        ThrowUtils.throwIf(exchangeOrder == null, ErrorCode.NOT_FOUND_ERROR);
        // 获取封装类
        return ResultUtils.success(exchangeOrder);
    }


    @GetMapping("/order/get/vo")
    public BaseResponse<ExchangeOrderVO> getExchangeOrderVOById(long id, HttpServletRequest request) {
        ThrowUtils.throwIf(id <= 0, ErrorCode.PARAMS_ERROR);

        // 查询数据库获取订单信息
        ExchangeOrder exchangeOrder = exchangeOrderService.getById(id);
        ThrowUtils.throwIf(exchangeOrder == null, ErrorCode.NOT_FOUND_ERROR);

        // 创建VO对象并复制基本属性
        ExchangeOrderVO exchangeOrderVO = new ExchangeOrderVO();
        BeanUtils.copyProperties(exchangeOrder, exchangeOrderVO);

        // 设置商品信息
        if (exchangeOrder.getProductId() != null) {
            Product product = productService.getById(exchangeOrder.getProductId());
            if (product != null) {
                ProductVO productVO = new ProductVO();
                BeanUtils.copyProperties(product, productVO);
                exchangeOrderVO.setProduct(productVO);
            }
        }

        // 设置状态文本
        ExchangeOrderStatusEnum statusEnum = ExchangeOrderStatusEnum.getEnumByValue(exchangeOrder.getStatus());
        if (statusEnum != null) {
            exchangeOrderVO.setStatusText(statusEnum.getText());
        }

        return ResultUtils.success(exchangeOrderVO);
    }

}
