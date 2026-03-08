package com.fanlab.push.application.service;

import lombok.Data;

/**
 * 数据更新结果
 */
@Data
public class UpdateResult {

    /**
     * 是否成功
     */
    private boolean success;

    /**
     * 消息
     */
    private String message;

    /**
     * 更新成功的ETF数量
     */
    private int successCount;

    /**
     * 更新失败的ETF数量
     */
    private int failCount;

    /**
     * 详细信息
     */
    private String details;

    public static UpdateResult success(String message) {
        UpdateResult result = new UpdateResult();
        result.setSuccess(true);
        result.setMessage(message);
        return result;
    }

    public static UpdateResult success(String message, int successCount, int failCount) {
        UpdateResult result = new UpdateResult();
        result.setSuccess(true);
        result.setMessage(message);
        result.setSuccessCount(successCount);
        result.setFailCount(failCount);
        return result;
    }

    public static UpdateResult success(String message, int successCount, int failCount, String details) {
        UpdateResult result = new UpdateResult();
        result.setSuccess(true);
        result.setMessage(message);
        result.setSuccessCount(successCount);
        result.setFailCount(failCount);
        result.setDetails(details);
        return result;
    }

    public static UpdateResult failure(String message) {
        UpdateResult result = new UpdateResult();
        result.setSuccess(false);
        result.setMessage(message);
        return result;
    }

    public static UpdateResult failure(String message, String details) {
        UpdateResult result = new UpdateResult();
        result.setSuccess(false);
        result.setMessage(message);
        result.setDetails(details);
        return result;
    }
}
