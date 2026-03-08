package com.fanlab.push.domain.model.valueobject;

import lombok.Value;

/**
 * 交易数据值对象
 */
@Value
public class TradeData {
    /**
     * 成交量
     */
    private long volume;
    /**
     * 成交额
     */
    private double amount;
    
    public TradeData(long volume, double amount) {
        this.volume = volume;
        this.amount = amount;
    }
}
