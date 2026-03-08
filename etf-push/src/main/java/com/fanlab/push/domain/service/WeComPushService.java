package com.fanlab.push.domain.service;

/**
 * 企业微信推送服务
 */
public interface WeComPushService {

    /**
     * 推送ETF数据到企业微信群
     */
    void pushEtfData();

    /**
     * 手动触发推送
     */
    void manualPush();
}
