package com.shihaolu.ewhat.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shihaolu.ewhat.model.dto.exchangeorder.ExchangeOrderAddRequest;
import com.shihaolu.ewhat.model.dto.exchangeorder.ExchangeOrderQueryRequest;
import com.shihaolu.ewhat.model.entity.ExchangeOrder;
import com.shihaolu.ewhat.model.entity.User;

/**
* @author lushihao
* @description 针对表【exchange_order(兑换订单表)】的数据库操作Service
* @createDate 2025-09-06 03:00:38
*/
public interface ExchangeOrderService extends IService<ExchangeOrder> {

    Long createOrder(User loginUser, ExchangeOrderAddRequest exchangeOrderAddRequest);


    /**
     * 取消订单
     * @param orderId 订单ID
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean cancelOrder(Long orderId, Long userId);

    /**
     * 处理订单（管理员操作）
     * @param orderId 订单ID
     * @param status 新状态
     * @return 是否成功
     */
    boolean processOrder(Long orderId, Integer status);

    QueryWrapper<ExchangeOrder> getQueryWrapper(ExchangeOrderQueryRequest exchangeOrderQueryRequest);
}
