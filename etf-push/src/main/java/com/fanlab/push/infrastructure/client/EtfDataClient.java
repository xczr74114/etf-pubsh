package com.fanlab.push.infrastructure.client;

import com.fanlab.push.infrastructure.client.dto.EtfDataResultDTO;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class EtfDataClient {

    private final SinaFinanceClient sinaFinanceClient;
    private final AkShareClient akShareClient;

    public EtfDataClient() {
        this.sinaFinanceClient = new SinaFinanceClient();
        this.akShareClient = new AkShareClient();
    }

    /**
     * 获取ETF完整数据
     */
    public EtfDataResultDTO fetchEtfData(String code) {
        Map<String, String> sinaData = fetchTradeData(code);
        if (sinaData == null || sinaData.isEmpty()) {
            return null;
        }

        Double pe = fetchPeData(code);
        return buildEtfDataResult(code, sinaData, pe);
    }

    /**
     * 获取交易数据
     */
    private Map<String, String> fetchTradeData(String code) {
        try {
            String rawData = sinaFinanceClient.fetchEtfData(code);
            return sinaFinanceClient.parseEtfData(rawData);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 获取PE数据
     */
    private Double fetchPeData(String code) {
        return akShareClient.fetchPeData(code);
    }

    /**
     * 构建ETF数据结果
     */
    private EtfDataResultDTO buildEtfDataResult(String code, Map<String, String> data, Double pe) {
        EtfDataResultDTO result = new EtfDataResultDTO();

        try {
            result.setFundCode(code);
            result.setFundName(data.get("fundName"));
            result.setCurrentPrice(Double.parseDouble(data.get("currentPrice")));
            result.setOpenPrice(Double.parseDouble(data.get("openPrice")));
            result.setPrevClose(Double.parseDouble(data.get("prevClose")));
            result.setHighPrice(Double.parseDouble(data.get("highPrice")));
            result.setLowPrice(Double.parseDouble(data.get("lowPrice")));
            result.setVolume(Long.parseLong(data.get("volume")));
            result.setAmount(Double.parseDouble(data.get("amount")));
            result.setBuy1Price(Double.parseDouble(data.get("buy1Price")));
            result.setBuy1Volume(Integer.parseInt(data.get("buy1Volume")));
            result.setSell1Price(Double.parseDouble(data.get("sell1Price")));
            result.setSell1Volume(Integer.parseInt(data.get("sell1Volume")));
            result.setTradeDate(java.time.LocalDate.parse(data.get("tradeDate")));
            result.setTradeTime(java.time.LocalTime.parse(data.get("tradeTime")));
            result.setPe(pe);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

        return result;
    }
}
