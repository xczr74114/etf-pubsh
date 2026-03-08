package com.fanlab.push.domain.service;

import com.fanlab.push.domain.model.entity.TradeHistory;

import java.time.LocalDate;
import java.util.List;

public interface TradeHistoryService {
    /**
     * 创建或更新交易历史
     */
    TradeHistory createOrUpdateTradeHistory(TradeHistory tradeHistory);
    
    /**
     * 根据ETF ID和交易日期获取交易历史
     */
    TradeHistory getTradeHistoryByEtfIdAndDate(Long etfId, LocalDate tradeDate);
    
    /**
     * 根据ETF ID获取交易历史列表
     */
    List<TradeHistory> getTradeHistoryByEtfId(Long etfId);
    
    /**
     * 获取所有交易历史
     */
    List<TradeHistory> getAllTradeHistory();
    
    /**
     * 验证交易历史数据的有效性
     */
    boolean validateTradeHistory(TradeHistory tradeHistory);
}
