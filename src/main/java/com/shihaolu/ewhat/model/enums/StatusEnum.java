package com.shihaolu.ewhat.model.enums;

import org.apache.commons.lang3.ObjectUtils;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 全局状态枚举
 * 用于表示各种实体的启用/禁用状态
 *
 * @author: lushihao
 * @version: 1.0
 * create: 2025-09-05 23:32
 */
public enum StatusEnum {

    /**
     * 启用状态
     */
    ENABLED("启用", 1),

    /**
     * 禁用状态
     */
    DISABLED("禁用", 0);

    private final String text;
    private final Integer value;

    StatusEnum(String text, Integer value) {
        this.text = text;
        this.value = value;
    }

    /**
     * 获取所有枚举值
     * @return 枚举值列表
     */
    public static List<Integer> getValues() {
        return Arrays.stream(values()).map(StatusEnum::getValue).collect(Collectors.toList());
    }

    /**
     * 根据整数值获取对应的枚举
     * @param value 整数值
     * @return 对应的枚举，如果找不到返回null
     */
    public static StatusEnum getEnumByValue(Integer value) {
        if (ObjectUtils.isEmpty(value)) {
            return null;
        }
        for (StatusEnum status : StatusEnum.values()) {
            if (status.value.equals(value)) {
                return status;
            }
        }
        return null;
    }

    /**
     * 根据文本获取对应的枚举
     * @param text 文本描述
     * @return 对应的枚举，如果找不到返回null
     */
    public static StatusEnum getEnumByText(String text) {
        if (ObjectUtils.isEmpty(text)) {
            return null;
        }
        for (StatusEnum status : StatusEnum.values()) {
            if (status.text.equals(text)) {
                return status;
            }
        }
        return null;
    }

    /**
     * 检查给定的值是否是有效的状态值
     * @param value 要检查的值
     * @return 如果是有效的状态值返回true，否则返回false
     */
    public static boolean isValidValue(Integer value) {
        return getEnumByValue(value) != null;
    }

    public Integer getValue() {
        return value;
    }

    public String getText() {
        return text;
    }

    @Override
    public String toString() {
        return text + "(" + value + ")";
    }
}