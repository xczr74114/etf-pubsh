package com.fanlab.push.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * ETF配置属性
 */
@Data
@Component
@ConfigurationProperties(prefix = "etf")
public class EtfConfigProperties {

    /**
     * 每日数据更新配置
     */
    private DailyUpdate dailyUpdate = new DailyUpdate();

    /**
     * 每日数据更新配置
     */
    @Data
    public static class DailyUpdate {
        /**
         * 需要更新数据的ETF代码列表
         */
        private List<String> codes;
    }
}
