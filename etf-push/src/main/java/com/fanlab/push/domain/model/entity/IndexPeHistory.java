package com.fanlab.push.domain.model.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 指数PE历史数据实体类
 */
@Data
@TableName("index_pe_history")
public class IndexPeHistory {

    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 对应ETF基金代码
     */
    private String fundCode;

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

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;
}
