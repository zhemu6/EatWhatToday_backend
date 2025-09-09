// ExchangeOrderVO.java
package com.shihaolu.ewhat.model.vo;

import com.shihaolu.ewhat.model.entity.Dishes;
import com.shihaolu.ewhat.model.entity.ExchangeOrder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.beans.BeanUtils;

import java.util.Map;

@Data
@EqualsAndHashCode(callSuper = true)
public class ExchangeOrderVO extends ExchangeOrder {

    /**
     * 商品信息
     */
    private ProductVO product;


    /**
     * 状态文本
     */
    private String statusText;

    /**
     * 封装类转对象
     */
    public static ExchangeOrder voToObj(ExchangeOrderVO exchangeOrderVO) {
        if (exchangeOrderVO == null) {
            return null;
        }
        ExchangeOrder exchangeOrder = new ExchangeOrder();
        BeanUtils.copyProperties(exchangeOrderVO, exchangeOrder);
        return exchangeOrder;
    }

    /**
     * 对象转封装类
     */
    public static ExchangeOrderVO objToVo(ExchangeOrder exchangeOrder) {
        if (exchangeOrder == null) {
            return null;
        }
        ExchangeOrderVO exchangeOrderVO = new ExchangeOrderVO();
        BeanUtils.copyProperties(exchangeOrder, exchangeOrderVO);
        return exchangeOrderVO;
    }

}