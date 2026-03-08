package com.fanlab.push.scheduler;

import com.fanlab.push.application.service.DailyDataUpdateService;
import com.fanlab.push.application.service.UpdateResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 每日数据更新定时任务
 */
@Slf4j
@Component
public class DailyDataUpdateScheduler {

    private final DailyDataUpdateService dailyDataUpdateService;

    @Autowired
    public DailyDataUpdateScheduler(DailyDataUpdateService dailyDataUpdateService) {
        this.dailyDataUpdateService = dailyDataUpdateService;
    }

    /**
     * 每日22:30执行数据更新
     */
    @Scheduled(cron = "0 30 22 * * ?")
    public void scheduledDailyUpdate() {
        log.info("定时任务：开始执行每日数据更新");

        try {
            UpdateResult result = dailyDataUpdateService.updateDailyDataWithConfig();

            if (result.isSuccess()) {
                log.info("定时任务：每日数据更新成功，成功: {}, 失败: {}",
                        result.getSuccessCount(), result.getFailCount());
            } else {
                log.error("定时任务：每日数据更新失败: {}", result.getMessage());
            }

        } catch (Exception e) {
            log.error("定时任务：执行每日数据更新时发生异常", e);
        }
    }
}
