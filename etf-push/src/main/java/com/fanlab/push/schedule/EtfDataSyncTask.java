package com.fanlab.push.schedule;

import com.fanlab.push.application.service.EtfPushApplicationService;
import com.fanlab.push.infrastructure.client.EtfDataClient;
import com.fanlab.push.infrastructure.client.dto.EtfDataResultDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class EtfDataSyncTask {

    @Autowired
    private EtfPushApplicationService etfPushApplicationService;

    @Autowired
    private EtfDataClient etfDataClient;

    // A股ETF代码
    private static final List<String> A_STOCK_ETF_CODES = Arrays.asList("510300", "510500");

    // 美股ETF代码
    private static final List<String> US_STOCK_ETF_CODES = Arrays.asList("513500", "159941");

    /**
     * 每天17:00获取A股ETF数据
     */
    @Scheduled(cron = "0 0 17 * * ?")
    public void fetchAStockEtfData() {
        fetchEtfData(A_STOCK_ETF_CODES);
    }

    /**
     * 每天22:00获取美股ETF数据
     */
    @Scheduled(cron = "0 0 22 * * ?")
    public void fetchUsStockEtfData() {
        fetchEtfData(US_STOCK_ETF_CODES);
    }

    /**
     * 手动触发获取所有ETF数据
     */
    public void fetchAllEtfData() {
        List<String> allCodes = Arrays.asList("510300", "510500", "513500", "159941");
        fetchEtfData(allCodes);
    }

    /**
     * 获取指定ETF代码的数据
     */
    private void fetchEtfData(List<String> codes) {
        for (String code : codes) {
            EtfDataResultDTO result = etfDataClient.fetchEtfData(code);
            if (result != null) {
                processEtfData(result);
                System.out.println("Successfully fetched data for ETF: " + code);
            } else {
                System.out.println("Failed to fetch data for ETF: " + code);
            }
        }
    }

    /**
     * 处理ETF数据更新
     */
    private void processEtfData(EtfDataResultDTO result) {
        etfPushApplicationService.processEtfDataUpdate(
                result.getFundCode(),
                result.getFundName(),
                result.getCurrentPrice(),
                result.getOpenPrice(),
                result.getPrevClose(),
                result.getHighPrice(),
                result.getLowPrice(),
                result.getVolume(),
                result.getAmount(),
                result.getBuy1Price(),
                result.getBuy1Volume(),
                result.getSell1Price(),
                result.getSell1Volume(),
                result.getTradeDate(),
                result.getTradeTime(),
                result.getPe()
        );
    }
}
