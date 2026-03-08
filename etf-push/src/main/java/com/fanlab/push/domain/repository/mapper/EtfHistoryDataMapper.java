package com.fanlab.push.domain.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fanlab.push.domain.model.entity.EtfHistoryData;
import org.apache.ibatis.annotations.Mapper;

/**
 * ETF历史数据Mapper
 */
@Mapper
public interface EtfHistoryDataMapper extends BaseMapper<EtfHistoryData> {
}
