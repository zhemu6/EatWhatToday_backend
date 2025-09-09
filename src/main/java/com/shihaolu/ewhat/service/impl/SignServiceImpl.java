package com.shihaolu.ewhat.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shihaolu.ewhat.common.ErrorCode;
import com.shihaolu.ewhat.exception.BusinessException;
import com.shihaolu.ewhat.mapper.ProductMapper;
import com.shihaolu.ewhat.mapper.SignRecordMapper;
import com.shihaolu.ewhat.model.entity.Product;
import com.shihaolu.ewhat.model.entity.SignRecord;
import com.shihaolu.ewhat.model.entity.User;
import com.shihaolu.ewhat.service.PointsRecordService;
import com.shihaolu.ewhat.service.ProductService;
import com.shihaolu.ewhat.service.SignService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Calendar;
import java.util.Date;

/**
 * @author: lushihao
 * @version: 1.0
 * create:   2025-09-06   2:26
 */
@Service
public class SignServiceImpl extends ServiceImpl<SignRecordMapper, SignRecord>
        implements SignService {

    @Resource
    private UserServiceImpl userService;
    @Resource
    private PointsRecordService pointsRecordService;


    @Override
    public int doSign(User user) {
        Long userId = user.getId();
        Date today = new Date();

        // 检查今天是否已签到
        if (isSignedToday(userId)) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "今日已签到");
        }
        // 计算连续签到天数
        int continuousDays = calculateContinuousDays(userId, today);

        // 计算本次签到获得的积分
        // 基础积分
        int basePoints = 10;
        // 连续签到奖励
        int bonusPoints = calculateBonusPoints(continuousDays);
        int totalPoints = basePoints + bonusPoints;

        // 保存签到记录
        SignRecord signRecord = new SignRecord();
        signRecord.setUserId(userId);
        signRecord.setSignDate(today);
        signRecord.setPointsEarned(totalPoints);
        signRecord.setIsContinuous(continuousDays > 1 ? 1 : 0);
        signRecord.setContinuousDays(continuousDays);
        signRecord.setBonusPoints(bonusPoints);
        this.save(signRecord);

        //更新用户积分
        userService.updateUserPoints(userId, totalPoints);
        // 记录积分变更
        pointsRecordService.recordPointsChange(userId, totalPoints, "sign", signRecord.getId());

        return totalPoints;
    }

    /**
     * 今天是否签到
     *
     * @param userId 用户ID
     * @return
     */
    @Override
    public boolean isSignedToday(Long userId) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date today = calendar.getTime();

        SignRecord todaySign = baseMapper.selectByUserIdAndDate(userId, today);
        return todaySign != null;
    }

    @Override
    public int getContinuousDays(Long userId) {
        SignRecord lastSignRecord = baseMapper.selectLastSignRecord(userId);
        return lastSignRecord != null ? lastSignRecord.getContinuousDays() : 0;
    }


    /**
     * 计算连续签到奖励积分
     */
    private int calculateBonusPoints(int continuousDays) {
        if (continuousDays >= 7) {
            // 连续7天及以上奖励20积分
            return 20;
        } else if (continuousDays >= 3) {
            // 连续3-6天奖励10积分
            return 10;
        } else {
            // 1-2天无额外奖励
            return 0;
        }
    }

    /**
     * 计算连续签到天数
     */
    private int calculateContinuousDays(Long userId, Date today) {
        SignRecord lastSignRecord = baseMapper.selectLastSignRecord(userId);

        if (lastSignRecord == null) {
            // 第一次签到
            return 1;
        }

        // 检查上次签到是否是昨天
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(today);
        calendar.add(Calendar.DAY_OF_MONTH, -1);
        Date yesterday = calendar.getTime();

        calendar.setTime(lastSignRecord.getSignDate());
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        Date lastSignDate = calendar.getTime();

        if (lastSignDate.equals(yesterday)) {
            // 连续签到
            return lastSignRecord.getContinuousDays() + 1;
        } else {
            // 断签后重新开始
            return 1;
        }
    }
}
