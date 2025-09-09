// ExchangeOrderStatusEnum.java
package com.shihaolu.ewhat.model.enums;

import lombok.Getter;
import org.apache.commons.lang3.ObjectUtils;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 兑换订单状态枚举
 *
 * @author lushihao
 */
@Getter
public enum ExchangeOrderStatusEnum {

    PENDING("待处理", 1),
    ACCEPTED("已接受", 2),
    COMPLETED("已完成", 3),
    CANCELLED("已取消", 4);

    private final String text;
    private final Integer value;

    ExchangeOrderStatusEnum(String text, Integer value) {
        this.text = text;
        this.value = value;
    }

    /**
     * 获取值列表
     */
    public static List<Integer> getValues() {
        return Arrays.stream(values()).map(item -> item.value).collect(Collectors.toList());
    }

    /**
     * 根据 value 获取枚举
     */
    public static ExchangeOrderStatusEnum getEnumByValue(Integer value) {
        if (ObjectUtils.isEmpty(value)) {
            return null;
        }
        for (ExchangeOrderStatusEnum anEnum : ExchangeOrderStatusEnum.values()) {
            if (anEnum.value.equals(value)) {
                return anEnum;
            }
        }
        return null;
    }

}