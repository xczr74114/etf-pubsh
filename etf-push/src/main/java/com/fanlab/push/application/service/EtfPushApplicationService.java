package com.fanlab.push.application.service;

import com.fanlab.push.domain.model.entity.EtfFund;
import com.fanlab.push.domain.model.valueobject.PriceData;
import com.fanlab.push.domain.model.valueobject.TradeData;
import com.fanlab.push.domain.service.EtfDataService;
import com.fanlab.push.domain.service.TradeHistoryService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class EtfPushApplicationService {
    
    private final EtfDataService etfDataService;
    private final TradeHistoryService tradeHistoryService;
    
    public EtfPushApplicationService(EtfDataService etfDataService, TradeHistoryService tradeHistoryService) {
        this.etfDataService = etfDataService;
        this.tradeHistoryService = tradeHistoryService;
    }
    
    /**
     * 处理ETF数据更新
     */
    public void processEtfDataUpdate(String fundCode, String fundName, double currentPrice, double openPrice, 
                                   double prevClose, double highPrice, double lowPrice, long volume, 
                                   double amount, double buy1Price, int buy1Volume, double sell1Price, 
                                   int sell1Volume, LocalDate tradeDate, LocalTime tradeTime, Double pe) {
        
        // 获取或创建ETF基金
        EtfFund etfFund = etfDataService.getEtfFundByCode(fundCode);
        if (etfFund == null) {
            etfFund = new EtfFund(fundCode, fundName);
            // 添加到领域服务
            ((com.fanlab.push.domain.service.impl.EtfDataServiceImpl) etfDataService).addEtfFund(etfFund);
        }
        
        // 创建价格数据和交易数据
        PriceData priceData = new PriceData(currentPrice, openPrice, prevClose, highPrice, lowPrice, 
                                           buy1Price, buy1Volume, sell1Price, sell1Volume);
        TradeData tradeData = new TradeData(volume, amount);
        
        // 更新ETF基金数据
        etfDataService.updateEtfPriceData(etfFund, priceData);
        etfDataService.updateEtfTradeData(etfFund, tradeData);
        etfDataService.updateEtfTradeTime(etfFund, tradeDate, tradeTime);
        
        if (pe != null) {
            etfDataService.updateEtfPeData(etfFund, pe);
        }
        
        // 保存交易历史
        saveTradeHistory(etfFund);
    }
    
    /**
     * 保存交易历史
     */
    private void saveTradeHistory(EtfFund etfFund) {
        if (etfFund.getId() != null && etfFund.getTradeDate() != null && etfFund.getPriceData() != null) {
            com.fanlab.push.domain.model.entity.TradeHistory tradeHistory = 
                new com.fanlab.push.domain.model.entity.TradeHistory(etfFund.getId(), etfFund.getTradeDate());
            
            tradeHistory.updateTradeData(
                etfFund.getPriceData().getOpenPrice(),
                etfFund.getPriceData().getHighPrice(),
                etfFund.getPriceData().getLowPrice(),
                etfFund.getPriceData().getCurrentPrice(),
                etfFund.getTradeData().getVolume(),
                etfFund.getTradeData().getAmount(),
                etfFund.getPriceData().getChange(),
                etfFund.getPriceData().getChangePercent()
            );
            
            if (etfFund.getPe() != null) {
                tradeHistory.updatePe(etfFund.getPe());
            }
            
            tradeHistoryService.createOrUpdateTradeHistory(tradeHistory);
        }
    }
    
    /**
     * 获取所有ETF基金数据
     */
    public List<EtfFund> getAllEtfFunds() {
        return etfDataService.getAllEtfFunds();
    }
    
    /**
     * 根据基金代码获取ETF基金数据
     */
    public EtfFund getEtfFundByCode(String fundCode) {
        return etfDataService.getEtfFundByCode(fundCode);
    }
}
