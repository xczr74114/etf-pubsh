package com.fanlab.push.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 企业微信群聊机器人配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "wecom.robot")
public class WeComRobotProperties {

    /**
     * Webhook URL
     * 从企业微信群聊机器人设置中获取
     * 示例: https://qyapi.weixin.qq.com/cgi-bin/webhook/send?key=xxx
     */
    private String webhookUrl;

    /**
     * 消息频率限制（每分钟限制 20 条）
     */
    private int rateLimit = 20;

    /**
     * 单条 Markdown 消息最大字节数
     */
    private int maxMessageBytes = 4096;

    /**
     * HTTP 连接超时（毫秒）
     */
    private int connectTimeout = 5000;

    /**
     * HTTP 读取超时（毫秒）
     */
    private int readTimeout = 10000;

    /**
     * 是否启用消息长度验证
     */
    private boolean enableMessageValidation = true;
}
