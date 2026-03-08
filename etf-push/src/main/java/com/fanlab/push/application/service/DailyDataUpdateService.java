package com.fanlab.push.application.service;

import java.util.List;

/**
 * 每日数据更新服务接口
 */
public interface DailyDataUpdateService {

    /**
     * 更新每日数据
     *
     * @param etfCodes ETF代码列表
     * @return 更新结果
     */
    UpdateResult updateDailyData(List<String> etfCodes);

    /**
     * 使用配置的ETF代码更新每日数据
     *
     * @return 更新结果
     */
    UpdateResult updateDailyDataWithConfig();
}
