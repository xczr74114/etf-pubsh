package com.fanlab.push.domain.model.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 指数PE历史数据DTO
 */
@Data
public class IndexPeHistoryDTO {

    /**
     * 指数数值
     */
    private BigDecimal indexValue;

    /**
     * 日期
     */
    private LocalDate date;

    /**
     * 等权静态市盈率
     */
    private BigDecimal equalWeightStaticPe;

    /**
     * 静态市盈率
     */
    private BigDecimal staticPe;

    /**
     * 静态市盈率中位数
     */
    private BigDecimal staticPeMedian;

    /**
     * 等权滚动市盈率
     */
    private BigDecimal equalWeightTtmPe;

    /**
     * 滚动市盈率
     */
    private BigDecimal ttmPe;

    /**
     * 滚动市盈率中位数
     */
    private BigDecimal ttmPeMedian;
}
