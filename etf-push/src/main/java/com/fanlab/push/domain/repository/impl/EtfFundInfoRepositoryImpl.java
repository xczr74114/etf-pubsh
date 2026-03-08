package com.fanlab.push.domain.repository.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fanlab.push.domain.repository.mapper.EtfFundInfoMapper;
import com.fanlab.push.domain.model.entity.EtfFundInfo;
import com.fanlab.push.domain.repository.EtfFundInfoRepository;
import org.springframework.stereotype.Repository;

/**
 * ETF基金信息仓储实现
 */
@Repository
public class EtfFundInfoRepositoryImpl extends ServiceImpl<EtfFundInfoMapper, EtfFundInfo>
        implements EtfFundInfoRepository {
    @Override
    public boolean save(EtfFundInfo entity) {
        return super.save(entity);
    }
}
