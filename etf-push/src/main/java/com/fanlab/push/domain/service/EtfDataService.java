package com.fanlab.push.domain.service;

import com.fanlab.push.domain.model.entity.EtfFund;
import com.fanlab.push.domain.model.valueobject.PriceData;
import com.fanlab.push.domain.model.valueobject.TradeData;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface EtfDataService {
    /**
     * 更新ETF基金的价格数据
     */
    void updateEtfPriceData(EtfFund etfFund, PriceData priceData);
    
    /**
     * 更新ETF基金的交易数据
     */
    void updateEtfTradeData(EtfFund etfFund, TradeData tradeData);
    
    /**
     * 更新ETF基金的PE数据
     */
    void updateEtfPeData(EtfFund etfFund, Double pe);
    
    /**
     * 更新ETF基金的交易时间
     */
    void updateEtfTradeTime(EtfFund etfFund, LocalDate tradeDate, LocalTime tradeTime);
    
    /**
     * 计算ETF基金的涨跌幅
     */
    double calculateChangePercent(double currentPrice, double prevClose);
    
    /**
     * 验证ETF基金数据的有效性
     */
    boolean validateEtfData(EtfFund etfFund);
    
    /**
     * 获取所有ETF基金
     */
    List<EtfFund> getAllEtfFunds();
    
    /**
     * 根据基金代码获取ETF基金
     */
    EtfFund getEtfFundByCode(String fundCode);
}
