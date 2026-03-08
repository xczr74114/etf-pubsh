package com.fanlab.push.domain.service;

import com.fanlab.push.domain.model.dto.EtfHistoryDataDTO;
import com.fanlab.push.domain.model.entity.EtfFundInfo;

import java.math.BigDecimal;
import java.util.List;

/**
 * 消息模板生成服务
 */
public interface MessageTemplateService {

    /**
     * 生成ETF数据推送消息
     *
     * @param etfInfos   ETF基金信息列表
     * @param etfDataList ETF数据映射（fundCode -> EtfHistoryDataDTO）
     * @param peMap      PE数据映射（fundCode -> PE值）
     * @param adviceMap  PE解读映射（fundCode -> PE解读文案）
     * @return Markdown格式的消息内容
     */
    String generatePushMessage(List<EtfFundInfo> etfInfos,
                               List<EtfHistoryDataDTO> etfDataList,
                               java.util.Map<String, BigDecimal> peMap,
                               java.util.Map<String, String> adviceMap);
}
