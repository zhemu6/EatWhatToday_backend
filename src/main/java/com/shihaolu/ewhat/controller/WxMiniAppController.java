package com.shihaolu.ewhat.controller;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaJscode2SessionResult;
import cn.binarywang.wx.miniapp.bean.WxMaUserInfo;
import com.shihaolu.ewhat.common.BaseResponse;
import com.shihaolu.ewhat.common.ErrorCode;
import com.shihaolu.ewhat.common.ResultUtils;
import com.shihaolu.ewhat.exception.BusinessException;
import com.shihaolu.ewhat.model.dto.user.WxMiniAppLoginRequest;
import com.shihaolu.ewhat.model.entity.User;
import com.shihaolu.ewhat.model.vo.LoginUserVO;
import com.shihaolu.ewhat.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import me.chanjar.weixin.common.error.WxErrorException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import static com.shihaolu.ewhat.service.impl.UserServiceImpl.SALT;

/**
 * 微信小程序控制器
 *
 * @author shihaolu
 */
@RestController
@RequestMapping("/wx/miniapp")
@Slf4j
@Api(tags = "微信小程序接口")
public class WxMiniAppController {

    @Resource
    private WxMaService wxMaService;

    @Resource
    private UserService userService;

    /**
     * 微信小程序登录
     *
     * @param wxMiniAppLoginRequest 登录请求
     * @param request               HTTP请求
     * @return 登录结果
     */
    @PostMapping("/login")
    @ApiOperation("微信小程序登录")
    public BaseResponse<LoginUserVO> wxMiniAppLogin(@RequestBody WxMiniAppLoginRequest wxMiniAppLoginRequest,
                                                    HttpServletRequest request) {
        String code = wxMiniAppLoginRequest.getCode();
        String encryptedData = wxMiniAppLoginRequest.getEncryptedData();
        String iv = wxMiniAppLoginRequest.getIv();

        if (StringUtils.isAnyBlank(code)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "code不能为空");
        }

        try {
            // 1. 通过code获取session_key和openid
            WxMaJscode2SessionResult sessionInfo = wxMaService.getUserService().getSessionInfo(code);
            String openid = sessionInfo.getOpenid();
            String sessionKey = sessionInfo.getSessionKey();

            if (StringUtils.isBlank(openid)) {
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, "获取微信用户信息失败");
            }

            // 2. 解密用户信息（如果提供了加密数据）
            WxMaUserInfo userInfo = null;
            if (StringUtils.isNotBlank(encryptedData) && StringUtils.isNotBlank(iv)) {
                userInfo = wxMaService.getUserService().getUserInfo(sessionKey, encryptedData, iv);
            }


            // 3. 根据openid查找或创建用户
            User user = userService.getOrCreateUserByWxMiniApp(openid, userInfo);

            // 4. 记录用户登录态
            request.getSession().setAttribute("user", user);

            return ResultUtils.success(userService.getLoginUserVO(user));

        } catch (WxErrorException e) {
            log.error("微信小程序登录失败", e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "微信登录失败：" + e.getError().getErrorMsg());
        }
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/get/login")
    @ApiOperation("获取当前登录用户")
    public BaseResponse<LoginUserVO> getLoginUser(HttpServletRequest request) {
        User user = userService.getLoginUser(request);
        return ResultUtils.success(userService.getLoginUserVO(user));
    }

    /**
     * 用户注销
     */
    @PostMapping("/logout")
    @ApiOperation("用户注销")
    public BaseResponse<Boolean> userLogout(HttpServletRequest request) {
        boolean result = userService.userLogout(request);
        return ResultUtils.success(result);
    }
}