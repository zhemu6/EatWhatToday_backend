package com.shihaolu.ewhat.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shihaolu.ewhat.common.ErrorCode;
import com.shihaolu.ewhat.constant.CommonConstant;
import com.shihaolu.ewhat.exception.BusinessException;
import com.shihaolu.ewhat.exception.ThrowUtils;
import com.shihaolu.ewhat.model.dto.exchangeorder.ExchangeOrderAddRequest;
import com.shihaolu.ewhat.model.dto.exchangeorder.ExchangeOrderQueryRequest;
import com.shihaolu.ewhat.model.entity.ExchangeOrder;
import com.shihaolu.ewhat.model.entity.Product;
import com.shihaolu.ewhat.model.entity.School;
import com.shihaolu.ewhat.model.entity.User;
import com.shihaolu.ewhat.model.enums.ExchangeOrderStatusEnum;
import com.shihaolu.ewhat.model.enums.StatusEnum;
import com.shihaolu.ewhat.service.ExchangeOrderService;
import com.shihaolu.ewhat.mapper.ExchangeOrderMapper;
import com.shihaolu.ewhat.service.PointsRecordService;
import com.shihaolu.ewhat.service.ProductService;
import com.shihaolu.ewhat.service.UserService;
import com.shihaolu.ewhat.utils.SqlUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Map;
import java.util.Objects;

/**
 * @author lushihao
 * @description 针对表【exchange_order(兑换订单表)】的数据库操作Service实现
 * @createDate 2025-09-06 03:00:38
 */
@Service
public class ExchangeOrderServiceImpl extends ServiceImpl<ExchangeOrderMapper, ExchangeOrder>
        implements ExchangeOrderService {
    @Resource
    private ProductService productService;

    @Resource
    private UserService userService;

    @Resource
    private PointsRecordService pointsRecordService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrder(User user, ExchangeOrderAddRequest exchangeOrderAddRequest) {
        // 商品ID
        Long productId = exchangeOrderAddRequest.getProductId();
        //兑换数量
        Integer quantity = exchangeOrderAddRequest.getQuantity();
        //联系信息
        String contactInfo = exchangeOrderAddRequest.getContactInfo();
        // 备注
        String remark = exchangeOrderAddRequest.getRemark();
        // 1.参数校验
        ThrowUtils.throwIf(productId == null, ErrorCode.PARAMS_ERROR, "商品ID不能为空");
        ThrowUtils.throwIf(quantity == null || quantity < 0, ErrorCode.PARAMS_ERROR, "兑换数量异常");
        ThrowUtils.throwIf(contactInfo == null, ErrorCode.PARAMS_ERROR, "联系信息不能为空");
        Product product = productService.getById(productId);
        // 1.1 验证商品
        ThrowUtils.throwIf(product == null, ErrorCode.NOT_FOUND_ERROR, "商品不存在");
        ThrowUtils.throwIf(!Objects.equals(product.getStatus(), StatusEnum.ENABLED.getValue()), ErrorCode.PARAMS_ERROR, "商品已下架");
        // 1.2 验证库存
        if (product.getStockQuantity() != -1 && product.getStockQuantity() < quantity) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "商品库存不足");
        }
        // 2. 计算所需积分
        int requiredPoints = product.getPointsRequired() * quantity;
        ThrowUtils.throwIf(user.getPoints() < requiredPoints, ErrorCode.OPERATION_ERROR, "积分不足");

        // 3. 生成订单号
        String orderNo = generateOrderNo();
        // 4. 生成兑换密钥
        String secretKey = RandomStringUtils.randomAlphanumeric(16);

        // 5. 创建订单
        ExchangeOrder order = new ExchangeOrder();
        order.setOrderNo(orderNo);
        order.setUserId(user.getId());
        order.setProductId(productId);
        order.setProductName(product.getName());
        order.setPointsUsed(requiredPoints);
        order.setQuantity(quantity);
        order.setStatus(ExchangeOrderStatusEnum.PENDING.getValue());
        order.setContactInfo(contactInfo);
        order.setSchoolId(user.getSchoolId());
        order.setRemark(remark);
        order.setSecretKey(secretKey);
        boolean saveResult = this.save(order);
        if (!saveResult) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "创建订单失败");
        }
        // 6. 扣除用户积分
        userService.updateUserPoints(user.getId(), -requiredPoints);

        // 7. 记录积分变更
        pointsRecordService.recordPointsChange(user.getId(), -requiredPoints, "exchange", order.getId());

        // 8. 减少商品库存（如果不是无限库存）
        if (product.getStockQuantity() != -1) {
            Product updateProduct = new Product();
            updateProduct.setId(productId);
            updateProduct.setStockQuantity(product.getStockQuantity() - quantity);
            productService.updateById(updateProduct);
        }
        return order.getId();
    }

    /**
     * 取消订单
     *
     * @param orderId 订单ID
     * @param userId  用户ID
     * @return 是否成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOrder(Long orderId, Long userId) {
        ExchangeOrder order = this.getById(orderId);
        ThrowUtils.throwIf(order == null, ErrorCode.NOT_FOUND_ERROR, "订单不存在");
        // 只有本人可以取消订单
        ThrowUtils.throwIf(!order.getUserId().equals(userId), ErrorCode.NO_AUTH_ERROR, "无权操作此订单");
        // 只有待处理订单可以取消
        ThrowUtils.throwIf(!order.getStatus().equals(ExchangeOrderStatusEnum.PENDING.getValue()), ErrorCode.OPERATION_ERROR, "只有待处理订单可以取消");
        // 更新订单状态
        ExchangeOrder updateOrder = new ExchangeOrder();
        updateOrder.setId(orderId);
        updateOrder.setStatus(ExchangeOrderStatusEnum.CANCELLED.getValue());
        boolean updateResult = this.updateById(updateOrder);
        if (updateResult) {

            // 返还用户积分
            userService.updateUserPoints(userId, order.getPointsUsed());
            // 记录积分变更
            pointsRecordService.recordPointsChange(userId, order.getPointsUsed(), "exchange", orderId);
            // 恢复商品库存（如果不是无限库存）
            Product product = productService.getById(order.getProductId());
            if (product != null && product.getStockQuantity() != -1) {
                Product updateProduct = new Product();
                updateProduct.setId(order.getProductId());
                updateProduct.setStockQuantity(product.getStockQuantity() + order.getQuantity());
                productService.updateById(updateProduct);
            }
        }
        return updateResult;
    }

    /**
     * 处理订单（管理员操作） 处理已接收
     *
     * @param orderId 订单ID
     * @param status  新状态
     * @return 是否成功
     */
    @Override
    public boolean processOrder(Long orderId, Integer status) {
        ExchangeOrder order = this.getById(orderId);
        ThrowUtils.throwIf(order == null, ErrorCode.NOT_FOUND_ERROR, "订单不存在");

        ExchangeOrder updateOrder = new ExchangeOrder();
        updateOrder.setId(orderId);
        updateOrder.setStatus(status);

        // 如果是已完成状态，设置完成时间
        if (ExchangeOrderStatusEnum.COMPLETED.getValue().equals(status)) {
            updateOrder.setCompletedAt(new Date());
        }
        // 如果是已接受状态，设置处理时间
        else if (ExchangeOrderStatusEnum.ACCEPTED.getValue().equals(status)) {
            updateOrder.setProcessedAt(new Date());
        }
        return this.updateById(updateOrder);
    }

    @Override
    public QueryWrapper<ExchangeOrder> getQueryWrapper(ExchangeOrderQueryRequest exchangeOrderQueryRequest) {
        QueryWrapper<ExchangeOrder> queryWrapper = new QueryWrapper<>();
        if (exchangeOrderQueryRequest == null) {
            return queryWrapper;
        }
        Long id = exchangeOrderQueryRequest.getId();
        String orderNo = exchangeOrderQueryRequest.getOrderNo();
        Long userId = exchangeOrderQueryRequest.getUserId();
        Long productId = exchangeOrderQueryRequest.getProductId();
        String productName = exchangeOrderQueryRequest.getProductName();
        Long schoolId = exchangeOrderQueryRequest.getSchoolId();

        Integer status = exchangeOrderQueryRequest.getStatus();

        String secretKey = exchangeOrderQueryRequest.getSecretKey();
        String sortField = exchangeOrderQueryRequest.getSortField();
        String sortOrder = exchangeOrderQueryRequest.getSortOrder();

        queryWrapper.eq(ObjectUtils.isNotEmpty(id), "id", id);
        queryWrapper.like(StringUtils.isNotBlank(orderNo), "orderNo", orderNo);
        queryWrapper.eq(ObjectUtils.isNotEmpty(userId), "userId", userId);
        queryWrapper.eq(ObjectUtils.isNotEmpty(productId), "productId", productId);
        queryWrapper.eq(ObjectUtils.isNotEmpty(schoolId), "schoolId", schoolId);
        queryWrapper.like(StringUtils.isNotBlank(productName), "productName", productName);
        queryWrapper.eq(ObjectUtils.isNotEmpty(status), "status", status);
        queryWrapper.eq(ObjectUtils.isNotEmpty(secretKey), "secretKey", secretKey);

        queryWrapper.orderBy(SqlUtils.validSortField(sortField), sortOrder.equals(CommonConstant.SORT_ORDER_ASC),
                sortField);

        return queryWrapper;
    }

    /**
     * 生成订单号
     */
    private String generateOrderNo() {
        return "EO" + System.currentTimeMillis() + RandomStringUtils.randomNumeric(6);
    }


}




