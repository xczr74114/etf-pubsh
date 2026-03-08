package com.fanlab.push.domain.service.impl;

import com.fanlab.push.domain.model.entity.EtfFund;
import com.fanlab.push.domain.model.valueobject.PriceData;
import com.fanlab.push.domain.model.valueobject.TradeData;
import com.fanlab.push.domain.service.EtfDataService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class EtfDataServiceImpl implements EtfDataService {
    
    // 模拟存储ETF基金数据
    private final Map<String, EtfFund> etfFundMap = new ConcurrentHashMap<>();
    
    @Override
    public void updateEtfPriceData(EtfFund etfFund, PriceData priceData) {
        etfFund.updatePriceData(priceData);
    }
    
    @Override
    public void updateEtfTradeData(EtfFund etfFund, TradeData tradeData) {
        etfFund.updateTradeData(tradeData);
    }
    
    @Override
    public void updateEtfPeData(EtfFund etfFund, Double pe) {
        etfFund.updatePe(pe);
    }
    
    @Override
    public void updateEtfTradeTime(EtfFund etfFund, LocalDate tradeDate, LocalTime tradeTime) {
        etfFund.updateTradeTime(tradeDate, tradeTime);
    }
    
    @Override
    public double calculateChangePercent(double currentPrice, double prevClose) {
        if (prevClose == 0) {
            return 0;
        }
        return ((currentPrice - prevClose) / prevClose) * 100;
    }
    
    @Override
    public boolean validateEtfData(EtfFund etfFund) {
        return etfFund != null && etfFund.getFundCode() != null && etfFund.getFundName() != null;
    }
    
    @Override
    public List<EtfFund> getAllEtfFunds() {
        return new ArrayList<>(etfFundMap.values());
    }
    
    @Override
    public EtfFund getEtfFundByCode(String fundCode) {
        return etfFundMap.get(fundCode);
    }
    
    // 添加ETF基金到存储
    public void addEtfFund(EtfFund etfFund) {
        if (validateEtfData(etfFund)) {
            etfFundMap.put(etfFund.getFundCode(), etfFund);
        }
    }
}
