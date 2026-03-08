package com.fanlab.push.infrastructure.client.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * ETF数据结果DTO
 */
@Data
public class EtfDataResultDTO {

    /**
     * ETF基金代码
     */
    private String fundCode;
    /**
     * ETF基金名称
     */
    private String fundName;
    /**
     * 当前价格
     */
    private double currentPrice;
    /**
     * 开盘价
     */
    private double openPrice;
    /**
     * 昨收价
     */
    private double prevClose;
    /**
     * 最高价
     */
    private double highPrice;
    /**
     * 最低价
     */
    private double lowPrice;
    /**
     * 成交量
     */
    private long volume;
    /**
     * 成交额
     */
    private double amount;
    /**
     * 买一价
     */
    private double buy1Price;
    /**
     * 买一量
     */
    private int buy1Volume;
    /**
     * 卖一价
     */
    private double sell1Price;
    /**
     * 卖一量
     */
    private int sell1Volume;
    /**
     * 交易日期
     */
    private LocalDate tradeDate;
    /**
     * 交易时间
     */
    private LocalTime tradeTime;
    /**
     * 市盈率
     */
    private Double pe;
}
