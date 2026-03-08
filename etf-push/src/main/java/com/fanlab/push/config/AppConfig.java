package com.fanlab.push.config;

import com.fanlab.push.application.service.EtfPushApplicationService;
import com.fanlab.push.domain.service.EtfDataService;
import com.fanlab.push.domain.service.TradeHistoryService;
import com.fanlab.push.domain.service.impl.EtfDataServiceImpl;
import com.fanlab.push.domain.service.impl.TradeHistoryServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {
    
    @Bean
    public EtfDataService etfDataService() {
        return new EtfDataServiceImpl();
    }
    
    @Bean
    public TradeHistoryService tradeHistoryService() {
        return new TradeHistoryServiceImpl();
    }
    
    @Bean
    public EtfPushApplicationService etfPushApplicationService(EtfDataService etfDataService, TradeHistoryService tradeHistoryService) {
        return new EtfPushApplicationService(etfDataService, tradeHistoryService);
    }
}
