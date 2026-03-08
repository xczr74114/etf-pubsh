package com.fanlab.push.domain.service.impl;

import com.fanlab.push.domain.constants.CommonConstants;
import com.fanlab.push.domain.model.dto.EtfHistoryDataDTO;
import com.fanlab.push.domain.model.entity.EtfFundInfo;
import com.fanlab.push.domain.service.MessageTemplateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 消息模板生成服务实现
 */
@Slf4j
@Service
public class MessageTemplateServiceImpl implements MessageTemplateService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public String generatePushMessage(List<EtfFundInfo> etfInfos,
                                       List<EtfHistoryDataDTO> etfDataList,
                                       Map<String, BigDecimal> peMap,
                                       Map<String, String> adviceMap) {

        Map<String, EtfHistoryDataDTO> dataMap = new HashMap<>();
        for (EtfHistoryDataDTO dto : etfDataList) {
            dataMap.put(dto.getFundCode(), dto);
        }

        StringBuilder message = new StringBuilder();

        buildHeader(message, etfInfos.size());

        for (EtfFundInfo etfInfo : etfInfos) {
            buildEtfInfo(message, etfInfo, dataMap.get(etfInfo.getFundCode()),
                    peMap.get(etfInfo.getFundCode()), adviceMap.get(etfInfo.getFundCode()));
        }

        buildFooter(message);

        return message.toString();
    }

    /**
     * 构建消息头部
     */
    private void buildHeader(StringBuilder message, int count) {
        message.append(CommonConstants.MESSAGE_TITLE).append("\n");
        message.append("推送时间: ").append(LocalDateTime.now().format(FORMATTER)).append("\n");
        message.append("总计: ").append(count).append(" 只 ETF").append("\n\n");
    }

    /**
     * 构建ETF信息
     */
    private void buildEtfInfo(StringBuilder message, EtfFundInfo etfInfo,
                               EtfHistoryDataDTO data, BigDecimal pe, String advice) {

        message.append(CommonConstants.ETF_INFO_LABEL).append("\n");
        message.append("- 名称: ").append(etfInfo.getFundName()).append("\n");
        message.append("- 代码: ").append(etfInfo.getFundCode()).append("\n");

        if (data != null) {
            message.append("- 开盘价: ").append(data.getOpen()).append("\n");
            message.append("- 收盘价: ").append(data.getClose()).append("\n");
            message.append("- 最高价: ").append(data.getHigh()).append("\n");
            message.append("- 最低价: ").append(data.getLow()).append("\n");
        } else {
            message.append("- 开盘价: 暂无数据\n");
            message.append("- 收盘价: 暂无数据\n");
            message.append("- 最高价: 暂无数据\n");
            message.append("- 最低价: 暂无数据\n");
        }

        if (pe != null) {
            message.append("- 当日PE: ").append(pe).append("\n");
        } else {
            message.append("- 当日PE: ").append(CommonConstants.NO_PE_DATA).append("\n");
        }

        message.append("- PE解读: ").append(advice != null ? advice : CommonConstants.NO_PE_DATA).append("\n\n");
    }

    /**
     * 构建消息尾部
     */
    private void buildFooter(StringBuilder message) {
        message.append(CommonConstants.SEPARATOR).append("\n");
        message.append(CommonConstants.DATA_SOURCE).append("\n");
        message.append(CommonConstants.UPDATE_CYCLE);
    }
}
