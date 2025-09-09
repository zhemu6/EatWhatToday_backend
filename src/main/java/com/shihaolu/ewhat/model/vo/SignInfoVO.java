// SignInfoVO.java
package com.shihaolu.ewhat.model.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * @author lushihao
 */
@Data
public class SignInfoVO implements Serializable {


    private static final long serialVersionUID = 3772061564544628786L;
    /**
     * 今日是否已签到
     */
    private Boolean signedToday;

    /**
     * 连续签到天数
     */
    private Integer continuousDays;
    /**
     * 总分数
     */

}