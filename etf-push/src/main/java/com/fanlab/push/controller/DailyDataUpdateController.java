package com.fanlab.push.controller;

import com.fanlab.push.application.service.DailyDataUpdateService;
import com.fanlab.push.application.service.UpdateResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 每日数据更新控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/daily-update")
public class DailyDataUpdateController {

    private final DailyDataUpdateService dailyDataUpdateService;

    @Autowired
    public DailyDataUpdateController(DailyDataUpdateService dailyDataUpdateService) {
        this.dailyDataUpdateService = dailyDataUpdateService;
    }

    /**
     * 手动触发每日数据更新
     *
     * @return 更新结果
     */
    @PostMapping("/trigger")
    public UpdateResult triggerDailyUpdate() {
        log.info("收到手动触发每日数据更新请求");

        try {
            UpdateResult result = dailyDataUpdateService.updateDailyDataWithConfig();

            if (result.isSuccess()) {
                log.info("手动触发每日数据更新成功");
            } else {
                log.error("手动触发每日数据更新失败: {}", result.getMessage());
            }

            return result;

        } catch (Exception e) {
            log.error("手动触发每日数据更新时发生异常", e);
            return UpdateResult.failure("系统异常: " + e.getMessage());
        }
    }
}
