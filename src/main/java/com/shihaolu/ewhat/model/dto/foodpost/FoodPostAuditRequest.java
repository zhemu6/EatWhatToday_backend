package com.shihaolu.ewhat.model.dto.foodpost;

import lombok.Data;

import java.io.Serializable;

/**
 * 美食动态审核请求
 * @author lushihao
 */
@Data
public class FoodPostAuditRequest implements Serializable {

    /**
     * 动态 id
     */
    private Long id;

    /**
     * 审核状态：1-通过，2-拒绝
     */
    private Integer auditStatus;

    /**
     * 审核意见
     */
    private String auditRemark;

    private static final long serialVersionUID = 1L;
}