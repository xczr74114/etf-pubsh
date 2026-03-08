package com.fanlab.push.domain.service;

import com.fanlab.push.domain.model.entity.IndexPeHistory;

import java.math.BigDecimal;
import java.util.List;

/**
 * PE分位计算服务
 */
public interface PePercentileService {

    /**
     * 计算PE分位数
     *
     * @param currentPe 当前PE值
     * @param fundCode  ETF基金代码
     * @return PE分位数（百分比）
     */
    BigDecimal calculatePePercentile(BigDecimal currentPe, String fundCode);

    /**
     * 生成PE解读文案
     *
     * @param currentPe 当前PE值
     * @param fundCode  ETF基金代码
     * @return PE解读文案
     */
    String generatePeAdvice(BigDecimal currentPe, String fundCode);

    /**
     * 获取历史PE数据
     *
     * @param fundCode ETF基金代码
     * @return 历史PE数据列表
     */
    List<IndexPeHistory> getHistoryPeData(String fundCode);

    /**
     * 获取最新交易日的PE数据
     *
     * @param fundCode ETF基金代码
     * @return 最新PE数据
     */
    IndexPeHistory getLatestPeData(String fundCode);
}
