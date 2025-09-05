package com.shihaolu.ewhat.model.dto.user;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 微信小程序登录请求
 *
 * @author shihaolu
 */
@Data
@ApiModel("微信小程序登录请求")
public class WxMiniAppLoginRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 微信登录凭证code
     */
    @ApiModelProperty("微信登录凭证code")
    private String code;

    /**
     * 加密数据
     */
    @ApiModelProperty("加密的用户数据")
    private String encryptedData;

    /**
     * 初始向量
     */
    @ApiModelProperty("加密算法的初始向量")
    private String iv;
}