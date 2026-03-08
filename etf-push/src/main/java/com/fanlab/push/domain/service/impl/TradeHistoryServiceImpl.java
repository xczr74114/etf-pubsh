package com.fanlab.push.domain.service.impl;

import com.fanlab.push.domain.model.entity.TradeHistory;
import com.fanlab.push.domain.service.TradeHistoryService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TradeHistoryServiceImpl implements TradeHistoryService {
    
    // 模拟存储交易历史数据，使用ETF ID和交易日期作为键
    private final Map<String, TradeHistory> tradeHistoryMap = new ConcurrentHashMap<>();
    private long nextId = 1;
    
    @Override
    public TradeHistory createOrUpdateTradeHistory(TradeHistory tradeHistory) {
        if (validateTradeHistory(tradeHistory)) {
            String key = generateKey(tradeHistory.getEtfId(), tradeHistory.getTradeDate());
            if (tradeHistory.getId() == null) {
                tradeHistory.setId(nextId++);
            }
            tradeHistoryMap.put(key, tradeHistory);
            return tradeHistory;
        }
        return null;
    }
    
    @Override
    public TradeHistory getTradeHistoryByEtfIdAndDate(Long etfId, LocalDate tradeDate) {
        String key = generateKey(etfId, tradeDate);
        return tradeHistoryMap.get(key);
    }
    
    @Override
    public List<TradeHistory> getTradeHistoryByEtfId(Long etfId) {
        List<TradeHistory> result = new ArrayList<>();
        for (TradeHistory history : tradeHistoryMap.values()) {
            if (history.getEtfId().equals(etfId)) {
                result.add(history);
            }
        }
        return result;
    }
    
    @Override
    public List<TradeHistory> getAllTradeHistory() {
        return new ArrayList<>(tradeHistoryMap.values());
    }
    
    @Override
    public boolean validateTradeHistory(TradeHistory tradeHistory) {
        return tradeHistory != null && tradeHistory.getEtfId() != null && tradeHistory.getTradeDate() != null;
    }
    
    private String generateKey(Long etfId, LocalDate tradeDate) {
        return etfId + "_" + tradeDate.toString();
    }
}
