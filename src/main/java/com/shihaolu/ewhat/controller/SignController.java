package com.shihaolu.ewhat.controller;

import com.shihaolu.ewhat.common.BaseResponse;
import com.shihaolu.ewhat.common.ResultUtils;
import com.shihaolu.ewhat.model.entity.User;
import com.shihaolu.ewhat.model.vo.SignInfoVO;
import com.shihaolu.ewhat.service.SignService;
import com.shihaolu.ewhat.service.UserService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * 签到功能
 *
 * @author: lushihao
 * @version: 1.0
 * create:   2025-09-06   2:18
 */
@RestController
@RequestMapping("/sign")
public class SignController {

    @Resource
    private SignService signService;

    @Resource
    private UserService userService;

    @PostMapping("/do")
    public BaseResponse<Integer> doSign(HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);
        int pointsEarned = signService.doSign(loginUser);
        return ResultUtils.success(pointsEarned);
    }

    /**
     * 获取签到信息（今日是否已签到、连续签到天数等）
     */
    @PostMapping("/info")
    public BaseResponse<SignInfoVO> getSignInfo(HttpServletRequest request) {
        User loginUser = userService.getLoginUser(request);

        boolean isSignedToday = signService.isSignedToday(loginUser.getId());
        int continuousDays = signService.getContinuousDays(loginUser.getId());

        SignInfoVO signInfoVO = new SignInfoVO();
        signInfoVO.setSignedToday(isSignedToday);
        signInfoVO.setContinuousDays(continuousDays);

        return ResultUtils.success(signInfoVO);
    }

}
