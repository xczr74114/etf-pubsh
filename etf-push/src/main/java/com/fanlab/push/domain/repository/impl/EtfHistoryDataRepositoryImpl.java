package com.fanlab.push.domain.repository.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fanlab.push.domain.repository.mapper.EtfHistoryDataMapper;
import com.fanlab.push.domain.model.entity.EtfHistoryData;
import com.fanlab.push.domain.repository.EtfHistoryDataRepository;
import org.springframework.stereotype.Repository;

/**
 * ETF历史数据仓储实现
 */
@Repository
public class EtfHistoryDataRepositoryImpl extends ServiceImpl<EtfHistoryDataMapper, EtfHistoryData>
        implements EtfHistoryDataRepository {
}
