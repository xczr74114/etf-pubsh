-- ====================================
-- 1. ETF基金信息表
-- ====================================
CREATE TABLE `etf_fund_info` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `fund_code` VARCHAR(10) NOT NULL COMMENT 'ETF基金代码',
  `fund_name` VARCHAR(100) NOT NULL COMMENT 'ETF基金名称',
  `index_name` VARCHAR(50) NOT NULL COMMENT '对应指数名称',
  `listing_date` DATE COMMENT '上市日期',
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_fund_code` (`fund_code`),
  KEY `idx_index_name` (`index_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='ETF基金信息表';

-- ====================================
-- 2. ETF历史数据表
-- ====================================
CREATE TABLE `etf_history_data` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `fund_code` VARCHAR(10) NOT NULL COMMENT 'ETF基金代码',
  `date` DATE NOT NULL COMMENT '交易日期',
  `open` DECIMAL(10, 4) COMMENT '开盘价',
  `high` DECIMAL(10, 4) COMMENT '最高价',
  `low` DECIMAL(10, 4) COMMENT '最低价',
  `close` DECIMAL(10, 4) COMMENT '收盘价',
  `volume` BIGINT COMMENT '成交量',
  `amount` DECIMAL(20, 2) COMMENT '成交额',
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_fund_date` (`fund_code`, `date`),
  KEY `idx_fund_code` (`fund_code`),
  KEY `idx_date` (`date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='ETF历史数据表';

-- ====================================
-- 3. 指数PE历史数据表
-- ====================================
CREATE TABLE `index_pe_history` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `index_name` VARCHAR(50) NOT NULL COMMENT '指数名称',
  `index_code` VARCHAR(20) COMMENT '指数代码（如果有）',
  `date` DATE NOT NULL COMMENT '日期',
  `equal_weight_static_pe` DECIMAL(10, 2) COMMENT '等权静态市盈率',
  `static_pe` DECIMAL(10, 2) COMMENT '静态市盈率',
  `static_pe_median` DECIMAL(10, 2) COMMENT '静态市盈率中位数',
  `equal_weight_ttm_pe` DECIMAL(10, 2) COMMENT '等权滚动市盈率',
  `ttm_pe` DECIMAL(10, 2) COMMENT '滚动市盈率',
  `ttm_pe_median` DECIMAL(10, 2) COMMENT '滚动市盈率中位数',
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_index_date` (`index_name`, `date`),
  KEY `idx_index_name` (`index_name`),
  KEY `idx_date` (`date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='指数PE历史数据表';

-- ====================================
-- 插入ETF基金基本信息
-- ====================================
INSERT INTO `etf_fund_info` (`fund_code`, `fund_name`, `index_name`) VALUES
('510300', '沪深300ETF', '沪深300'),
('510500', '中证500ETF', '中证500')
ON DUPLICATE KEY UPDATE
  `fund_name` = VALUES(`fund_name`),
  `index_name` = VALUES(`index_name`),
  `updated_at` = CURRENT_TIMESTAMP;
