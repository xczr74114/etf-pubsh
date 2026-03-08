package com.fanlab.push.domain.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * ETF基金信息实体类
 */
@Data
@TableName("etf_fund_info")
public class EtfFundInfo {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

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

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
