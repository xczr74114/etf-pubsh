package com.fanlab.push.domain.repository.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fanlab.push.domain.model.entity.IndexPeHistory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 指数PE历史数据Mapper
 */
@Mapper
public interface IndexPeHistoryMapper extends BaseMapper<IndexPeHistory> {
}
