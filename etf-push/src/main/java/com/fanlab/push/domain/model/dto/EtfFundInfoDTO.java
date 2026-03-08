package com.fanlab.push.domain.model.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * ETF基金信息DTO
 */
@Data
public class EtfFundInfoDTO {

    /**
     * ETF基金代码
     */
    private String fundCode;

    /**
     * ETF基金名称
     */
    private String fundName;

    /**
     * 对应指数名称
     */
    private String indexName;

    /**
     * 上市日期
     */
    private LocalDate listingDate;
}
