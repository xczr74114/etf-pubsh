package com.fanlab.push.controller;

import com.fanlab.push.application.service.UpdateResult;
import com.fanlab.push.domain.service.WeComPushService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * ETF推送控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/push")
public class EtfPushController {

    private final WeComPushService weComPushService;

    public EtfPushController(WeComPushService weComPushService) {
        this.weComPushService = weComPushService;
    }

    /**
     * 手动触发ETF数据推送
     *
     * @return 推送结果
     */
    @PostMapping("/trigger")
    public UpdateResult triggerPush() {
        log.info("收到手动触发ETF数据推送请求");

        try {
            weComPushService.manualPush();
            log.info("手动触发ETF数据推送成功");
            return UpdateResult.success("推送成功");
        } catch (Exception e) {
            log.error("手动触发ETF数据推送失败", e);
            return UpdateResult.failure("推送失败: " + e.getMessage());
        }
    }
}
