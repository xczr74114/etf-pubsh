package com.fanlab.push.domain.model.valueobject;

import lombok.Value;

/**
 * 价格数据值对象
 */
@Value
public class PriceData {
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
     * 涨跌额
     */
    private double change;
    /**
     * 涨跌幅
     */
    private double changePercent;
    
    public PriceData(double currentPrice, double openPrice, double prevClose, double highPrice, double lowPrice, 
                     double buy1Price, int buy1Volume, double sell1Price, int sell1Volume) {
        this.currentPrice = currentPrice;
        this.openPrice = openPrice;
        this.prevClose = prevClose;
        this.highPrice = highPrice;
        this.lowPrice = lowPrice;
        this.buy1Price = buy1Price;
        this.buy1Volume = buy1Volume;
        this.sell1Price = sell1Price;
        this.sell1Volume = sell1Volume;
        this.change = currentPrice - prevClose;
        this.changePercent = (change / prevClose) * 100;
    }
}
