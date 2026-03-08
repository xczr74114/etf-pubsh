package com.fanlab.push.domain.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fanlab.push.domain.constants.CommonConstants;
import com.fanlab.push.domain.model.entity.IndexPeHistory;
import com.fanlab.push.domain.repository.IndexPeHistoryRepository;
import com.fanlab.push.domain.service.PePercentileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * PE分位计算服务实现
 */
@Slf4j
@Service
public class PePercentileServiceImpl implements PePercentileService {

    private final IndexPeHistoryRepository repository;
    private static final BigDecimal LOW_PERCENTILE = new BigDecimal("30");
    private static final BigDecimal HIGH_PERCENTILE = new BigDecimal("70");

    public PePercentileServiceImpl(IndexPeHistoryRepository repository) {
        this.repository = repository;
    }

    @Override
    public BigDecimal calculatePePercentile(BigDecimal currentPe, String fundCode) {
        if (currentPe == null) {
            return BigDecimal.ZERO;
        }

        List<IndexPeHistory> historyList = getHistoryPeData(fundCode);

        if (historyList.isEmpty()) {
            log.warn("基金 {} 无历史PE数据", fundCode);
            return BigDecimal.ZERO;
        }

        if (historyList.size() < 30) {
            log.warn("基金 {} 历史数据不足30天，暂不计算分位", fundCode);
            return BigDecimal.ZERO;
        }

        long lessCount = historyList.stream()
                .filter(data -> data.getTtmPe() != null)
                .filter(data -> data.getTtmPe().compareTo(currentPe) < 0)
                .count();

        long totalCount = historyList.stream()
                .filter(data -> data.getTtmPe() != null)
                .count();

        if (totalCount == 0) {
            return BigDecimal.ZERO;
        }

        return new BigDecimal(lessCount)
                .multiply(new BigDecimal("100"))
                .divide(new BigDecimal(totalCount), 2, RoundingMode.HALF_UP);
    }

    @Override
    public String generatePeAdvice(BigDecimal currentPe, String fundCode) {
        if (currentPe == null) {
            return CommonConstants.NO_PE_DATA;
        }

        BigDecimal percentile = calculatePePercentile(currentPe, fundCode);

        if (percentile.equals(BigDecimal.ZERO)) {
            return CommonConstants.ADVICE_INSUFFICIENT;
        }

        String percentileStr = percentile.toString();
        if (percentile.compareTo(LOW_PERCENTILE) < 0) {
            return CommonConstants.ADVICE_LOW.replace("%s", percentileStr);
        } else if (percentile.compareTo(HIGH_PERCENTILE) <= 0) {
            return CommonConstants.ADVICE_MID.replace("%s", percentileStr);
        } else {
            return CommonConstants.ADVICE_HIGH.replace("%s", percentileStr);
        }
    }

    @Override
    public List<IndexPeHistory> getHistoryPeData(String fundCode) {
        QueryWrapper<IndexPeHistory> wrapper = new QueryWrapper<>();
        wrapper.eq("fund_code", fundCode);
        return repository.list(wrapper);
    }

    @Override
    public IndexPeHistory getLatestPeData(String fundCode) {
        QueryWrapper<IndexPeHistory> wrapper = new QueryWrapper<>();
        wrapper.eq("fund_code", fundCode);
        wrapper.orderByDesc("date");
        wrapper.last("LIMIT 1");
        return repository.getOne(wrapper);
    }
}
