package com.fanlab.push.domain.model.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 交易历史领域实体
 */
@Data
@EqualsAndHashCode(of = {"etfId", "tradeDate"})
public class TradeHistory {
    /**
     * 主键ID
     */
    private Long id;
    /**
     * ETF基金ID
     */
    private Long etfId;
    /**
     * 交易日期
     */
    private LocalDate tradeDate;
    /**
     * 开盘价
     */
    private double openPrice;
    /**
     * 最高价
     */
    private double highPrice;
    /**
     * 最低价
     */
    private double lowPrice;
    /**
     * 收盘价
     */
    private double closePrice;
    /**
     * 成交量
     */
    private long volume;
    /**
     * 成交额
     */
    private double amount;
    /**
     * 涨跌额
     */
    private double change;
    /**
     * 涨跌幅
     */
    private double changePercent;
    /**
     * 市盈率
     */
    private Double pe;
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    
    public TradeHistory(Long etfId, LocalDate tradeDate) {
        this.etfId = etfId;
        this.tradeDate = tradeDate;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public void updateTradeData(double openPrice, double highPrice, double lowPrice, double closePrice, 
                               long volume, double amount, double change, double changePercent) {
        this.openPrice = openPrice;
        this.highPrice = highPrice;
        this.lowPrice = lowPrice;
        this.closePrice = closePrice;
        this.volume = volume;
        this.amount = amount;
        this.change = change;
        this.changePercent = changePercent;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void updatePe(Double pe) {
        this.pe = pe;
        this.updatedAt = LocalDateTime.now();
    }
}
