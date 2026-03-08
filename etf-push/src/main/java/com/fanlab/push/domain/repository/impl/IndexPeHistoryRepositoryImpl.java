package com.fanlab.push.domain.repository.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fanlab.push.domain.repository.mapper.IndexPeHistoryMapper;
import com.fanlab.push.domain.model.entity.IndexPeHistory;
import com.fanlab.push.domain.repository.IndexPeHistoryRepository;
import org.springframework.stereotype.Repository;

/**
 * 指数PE历史数据仓储实现
 */
@Repository
public class IndexPeHistoryRepositoryImpl extends ServiceImpl<IndexPeHistoryMapper, IndexPeHistory>
        implements IndexPeHistoryRepository {
}
