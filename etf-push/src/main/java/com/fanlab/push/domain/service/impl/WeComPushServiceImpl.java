package com.fanlab.push.domain.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fanlab.push.domain.model.dto.EtfHistoryDataDTO;
import com.fanlab.push.domain.model.entity.EtfFundInfo;
import com.fanlab.push.domain.model.entity.EtfHistoryData;
import com.fanlab.push.domain.repository.EtfFundInfoRepository;
import com.fanlab.push.domain.repository.EtfHistoryDataRepository;
import com.fanlab.push.domain.repository.IndexPeHistoryRepository;
import com.fanlab.push.domain.service.MessageTemplateService;
import com.fanlab.push.domain.service.PePercentileService;
import com.fanlab.push.domain.service.WeComPushService;
import com.fanlab.push.infrastructure.wechat.WeComRobotClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 企业微信推送服务实现
 */
@Slf4j
@Service
public class WeComPushServiceImpl implements WeComPushService {

    private final EtfFundInfoRepository etfFundInfoRepository;
    private final EtfHistoryDataRepository etfHistoryDataRepository;
    private final IndexPeHistoryRepository indexPeHistoryRepository;
    private final PePercentileService pePercentileService;
    private final MessageTemplateService messageTemplateService;
    private final WeComRobotClient weComRobotClient;

    public WeComPushServiceImpl(EtfFundInfoRepository etfFundInfoRepository,
                                 EtfHistoryDataRepository etfHistoryDataRepository,
                                 IndexPeHistoryRepository indexPeHistoryRepository,
                                 PePercentileService pePercentileService,
                                 MessageTemplateService messageTemplateService,
                                 WeComRobotClient weComRobotClient) {
        this.etfFundInfoRepository = etfFundInfoRepository;
        this.etfHistoryDataRepository = etfHistoryDataRepository;
        this.indexPeHistoryRepository = indexPeHistoryRepository;
        this.pePercentileService = pePercentileService;
        this.messageTemplateService = messageTemplateService;
        this.weComRobotClient = weComRobotClient;
    }

    @Override
    public void pushEtfData() {
        long startTime = System.currentTimeMillis();
        log.info("开始推送ETF数据到企业微信群");

        try {
            List<EtfFundInfo> etfInfos = fetchAllEtfFunds();
            if (etfInfos.isEmpty()) {
                log.warn("未获取到ETF基金信息");
                return;
            }

            LocalDate latestDate = fetchLatestTradeDate();
            log.info("最新交易日: {}", latestDate);

            List<EtfHistoryDataDTO> etfDataList = fetchEtfHistoryData(latestDate);
            Map<String, BigDecimal> peMap = buildPeMap(etfInfos);
            Map<String, String> adviceMap = buildAdviceMap(etfInfos);

            String message = messageTemplateService.generatePushMessage(etfInfos, etfDataList, peMap, adviceMap);
            log.info("生成的消息内容:\n{}", message);

            weComRobotClient.sendMarkdownMessage(message);

            long endTime = System.currentTimeMillis();
            log.info("ETF数据推送成功，耗时: {}ms", endTime - startTime);

        } catch (Exception e) {
            long endTime = System.currentTimeMillis();
            log.error("ETF数据推送失败，耗时: {}ms", endTime - startTime, e);
            throw e;
        }
    }

    @Override
    public void manualPush() {
        log.info("手动触发推送ETF数据");
        pushEtfData();
    }

    /**
     * 获取所有ETF基金信息
     */
    private List<EtfFundInfo> fetchAllEtfFunds() {
        return etfFundInfoRepository.list();
    }

    /**
     * 获取最新交易日
     */
    private LocalDate fetchLatestTradeDate() {
        QueryWrapper<EtfHistoryData> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("date");
        wrapper.last("LIMIT 1");
        EtfHistoryData latestData = etfHistoryDataRepository.getOne(wrapper);

        return latestData != null ? latestData.getDate() : LocalDate.now();
    }

    /**
     * 获取指定交易日的ETF历史数据
     */
    private List<EtfHistoryDataDTO> fetchEtfHistoryData(LocalDate date) {
        QueryWrapper<EtfHistoryData> wrapper = new QueryWrapper<>();
        wrapper.eq("date", date);
        List<EtfHistoryData> dataList = etfHistoryDataRepository.list(wrapper);

        return dataList.stream()
                .map(this::convertToDTO)
                .toList();
    }

    /**
     * 构建PE数据映射
     */
    private Map<String, BigDecimal> buildPeMap(List<EtfFundInfo> etfInfos) {
        Map<String, BigDecimal> peMap = new HashMap<>();

        for (EtfFundInfo etfInfo : etfInfos) {
            var latestPeData = pePercentileService.getLatestPeData(etfInfo.getFundCode());
            if (latestPeData != null) {
                peMap.put(etfInfo.getFundCode(), latestPeData.getTtmPe());
            }
        }

        return peMap;
    }

    /**
     * 构建PE解读映射
     */
    private Map<String, String> buildAdviceMap(List<EtfFundInfo> etfInfos) {
        Map<String, String> adviceMap = new HashMap<>();

        for (EtfFundInfo etfInfo : etfInfos) {
            var latestPeData = pePercentileService.getLatestPeData(etfInfo.getFundCode());
            if (latestPeData != null) {
                String advice = pePercentileService.generatePeAdvice(latestPeData.getTtmPe(), etfInfo.getFundCode());
                adviceMap.put(etfInfo.getFundCode(), advice);
            } else {
                adviceMap.put(etfInfo.getFundCode(), "暂无PE数据");
            }
        }

        return adviceMap;
    }

    /**
     * 转换为DTO
     */
    private EtfHistoryDataDTO convertToDTO(EtfHistoryData entity) {
        EtfHistoryDataDTO dto = new EtfHistoryDataDTO();
        dto.setFundCode(entity.getFundCode());
        dto.setDate(entity.getDate());
        dto.setOpen(entity.getOpen());
        dto.setHigh(entity.getHigh());
        dto.setLow(entity.getLow());
        dto.setClose(entity.getClose());
        dto.setVolume(entity.getVolume());
        dto.setAmount(entity.getAmount());
        return dto;
    }
}
