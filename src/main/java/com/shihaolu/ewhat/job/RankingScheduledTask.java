package com.shihaolu.ewhat.job;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 榜单定时任务
 * @author lushihao
 */
@Component
@Slf4j
public class RankingScheduledTask {

    @Resource
    private RankingService rankingService;

    /**
     * 每周一凌晨2点生成周榜单
     */
    @Scheduled(cron = "0 0 2 ? * MON")
    public void generateWeeklyRanking() {
        log.info("开始生成周榜单");
        try {
            rankingService.generateWeeklyRanking();
            log.info("周榜单生成完成");
        } catch (Exception e) {
            log.error("生成周榜单失败", e);
        }
    }

    /**
     * 每月1号凌晨3点生成月榜单
     */
    @Scheduled(cron = "0 0 3 1 * ?")
    public void generateMonthlyRanking() {
        log.info("开始生成月榜单");
        try {
            rankingService.generateMonthlyRanking();
            log.info("月榜单生成完成");
        } catch (Exception e) {
            log.error("生成月榜单失败", e);
        }
    }

    /**
     * 每天凌晨4点清理过期榜单（保留3个月）
     */
    @Scheduled(cron = "0 0 4 * * ?")
    public void cleanExpiredRankings() {
        log.info("开始清理过期榜单");
        try {
            rankingService.cleanExpiredRankings();
            log.info("过期榜单清理完成");
        } catch (Exception e) {
            log.error("清理过期榜单失败", e);
        }
    }
}