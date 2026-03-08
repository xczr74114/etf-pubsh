package com.fanlab.push.domain.constants;

/**
 * 通用常量类
 */
public final class CommonConstants {

    /**
     * 通用免责声明（所有提示语后追加）
     */
    public static final String DISCLAIMER = "数据仅供参考，请独立决策。";

    /**
     * 低估区间提示语模板 (PE分位 < 30%)
     */
    public static final String ADVICE_LOW = "📈 **数据解读**：当前PE分位 %s%%，处于历史低估区(低于历史30%的时间)。历史上，该区间坚持定投的盈利概率较高。可根据自身情况酌情考虑。";

    /**
     * 合理区间提示语模板 (30% ≤ PE分位 ≤ 70%)
     */
    public static final String ADVICE_MID = "⚖️ **市场温度**：当前PE分位 %s%%，处于合理区间（位于历史30%%-70%%区间）。定投计划可按基础金额执行。";

    /**
     * 高估区间提示语模板 (PE分位 > 70%)
     */
    public static final String ADVICE_HIGH = "⚠️ **数据提醒**：当前PE分位 %s%%，处于历史高估区（高于历史70%的区间）。此区间市场波动可能较大，请结合自身情况谨慎决策。";

    /**
     * 数据不足提示语
     */
    public static final String ADVICE_INSUFFICIENT = "⚠️ **数据提醒**：历史数据不足，暂无分析。";

    /**
     * 暂无PE数据提示语
     */
    public static final String NO_PE_DATA = "暂无PE数据";

    /**
     * 消息标题
     */
    public static final String MESSAGE_TITLE = "📊 ETF 数据推送";

    /**
     * 数据来源
     */
    public static final String DATA_SOURCE = "数据来源: AKShare | Tushare";

    /**
     * 更新周期
     */
    public static final String UPDATE_CYCLE = "更新周期: 每日22:45后";

    /**
     * ETF信息标签
     */
    public static final String ETF_INFO_LABEL = "ETF 信息";

    /**
     * 分隔线
     */
    public static final String SEPARATOR = "---";

    private CommonConstants() {
        throw new UnsupportedOperationException("常量类不允许实例化");
    }
}
