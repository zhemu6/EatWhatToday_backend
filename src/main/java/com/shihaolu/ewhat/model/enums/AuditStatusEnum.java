package com.shihaolu.ewhat.model.enums;

import lombok.Getter;

/**
 * 审核状态枚举
 * @author lushihao
 */
@Getter
public enum AuditStatusEnum {

    PENDING(0, "待审核"),
    APPROVED(1, "已通过"),
    REJECTED(2, "已拒绝");

    private final int value;
    private final String text;

    AuditStatusEnum(int value, String text) {
        this.value = value;
        this.text = text;
    }

    /**
     * 根据值获取枚举
     */
    public static AuditStatusEnum getEnumByValue(Integer value) {
        if (value == null) {
            return null;
        }
        for (AuditStatusEnum anEnum : AuditStatusEnum.values()) {
            if (anEnum.value == value) {
                return anEnum;
            }
        }
        return null;
    }
}