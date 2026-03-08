package com.fanlab.push.domain.model.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * ETF历史数据DTO
 */
@Data
public class EtfHistoryDataDTO {

    /**
     * ETF基金代码
     */
    private String fundCode;

    /**
     * 交易日期
     */
    private LocalDate date;

    /**
     * 开盘价
     */
    private BigDecimal open;

    /**
     * 最高价
     */
    private BigDecimal high;

    /**
     * 最低价
     */
    private BigDecimal low;

    /**
     * 收盘价
     */
    private BigDecimal close;

    /**
     * 成交量
     */
    private Long volume;

    /**
     * 成交额
     */
    private BigDecimal amount;
}
