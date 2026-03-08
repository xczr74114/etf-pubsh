package com.fanlab.push.domain.model.entity;

import com.fanlab.push.domain.model.valueobject.PriceData;
import com.fanlab.push.domain.model.valueobject.TradeData;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

/**
 * ETF基金领域实体
 */
@Data
@EqualsAndHashCode(of = "fundCode")
public class EtfFund {
    /**
     * 主键ID
     */
    private Long id;
    /**
     * ETF基金代码
     */
    private String fundCode;
    /**
     * ETF基金名称
     */
    private String fundName;
    /**
     * 价格数据
     */
    private PriceData priceData;
    /**
     * 交易数据
     */
    private TradeData tradeData;
    /**
     * 市盈率
     */
    private Double pe;
    /**
     * 交易日期
     */
    private LocalDate tradeDate;
    /**
     * 交易时间
     */
    private LocalTime tradeTime;
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
    
    public EtfFund(String fundCode, String fundName) {
        this.fundCode = fundCode;
        this.fundName = fundName;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public void updatePriceData(PriceData priceData) {
        this.priceData = priceData;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void updateTradeData(TradeData tradeData) {
        this.tradeData = tradeData;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void updatePe(Double pe) {
        this.pe = pe;
        this.updatedAt = LocalDateTime.now();
    }
    
    public void updateTradeTime(LocalDate tradeDate, LocalTime tradeTime) {
        this.tradeDate = tradeDate;
        this.tradeTime = tradeTime;
        this.updatedAt = LocalDateTime.now();
    }
}
