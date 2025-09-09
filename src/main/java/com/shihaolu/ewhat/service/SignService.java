package com.shihaolu.ewhat.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shihaolu.ewhat.model.entity.SignRecord;
import com.shihaolu.ewhat.model.entity.User;

/**
 * 签到服务
 *
 * @author: lushihao
 * @version: 1.0
 * create:   2025-09-06   2:24
 */
public interface SignService extends IService<SignRecord> {

    /**
     * 用户签到
     *
     * @param user 用户信息
     * @return 签到获得的积分
     */
    int doSign(User user);

    /**
     * 检查用户今天是否已签到
     *
     * @param userId 用户ID
     * @return 是否已签到
     */
    boolean isSignedToday(Long userId);

    /**
     * 获取用户连续签到天数
     *
     * @param userId 用户ID
     * @return 连续签到天数
     */
    int getContinuousDays(Long userId);

}
