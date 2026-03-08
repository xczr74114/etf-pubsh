package com.fanlab.push.scheduler;

import com.fanlab.push.domain.service.WeComPushService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * ETF推送定时任务
 */
@Slf4j
@Component
public class EtfPushScheduler {

    private final WeComPushService weComPushService;

    public EtfPushScheduler(WeComPushService weComPushService) {
        this.weComPushService = weComPushService;
    }

    /**
     * 每日22:45执行ETF数据推送
     */
    @Scheduled(cron = "0 45 22 * * ?")
    public void scheduledPush() {
        log.info("定时任务：开始执行ETF数据推送");

        try {
            weComPushService.pushEtfData();
            log.info("定时任务：ETF数据推送成功");
        } catch (Exception e) {
            log.error("定时任务：ETF数据推送失败", e);
        }
    }
}
