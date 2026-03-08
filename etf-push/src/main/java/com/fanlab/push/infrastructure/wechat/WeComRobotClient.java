package com.fanlab.push.infrastructure.wechat;

import com.alibaba.fastjson2.JSON;
import com.fanlab.push.config.WeComRobotProperties;
import com.fanlab.push.infrastructure.wechat.dto.WeComMessageDTO;
import com.fanlab.push.infrastructure.wechat.exception.PushException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;

/**
 * 企业微信机器人客户端
 */
@Slf4j
@Component
public class WeComRobotClient {

    private static final RestTemplate restTemplate;

    static {
        restTemplate = new RestTemplate();
    }

    private final WeComRobotProperties properties;

    public WeComRobotClient(WeComRobotProperties properties) {
        this.properties = properties;
        configureRestTemplate();
    }

    /**
     * 发送Markdown消息
     *
     * @param content Markdown内容
     * @throws PushException 推送失败时抛出
     */
    public void sendMarkdownMessage(String content) {
        validateMessageLength(content);

        WeComMessageDTO message = new WeComMessageDTO(content);
        sendMessage(message);
    }

    /**
     * 验证消息长度
     */
    private void validateMessageLength(String content) {
        if (!properties.isEnableMessageValidation()) {
            return;
        }

        int byteLength = content.getBytes(StandardCharsets.UTF_8).length;
        if (byteLength > properties.getMaxMessageBytes()) {
            log.warn("消息长度超限，当前: {}字节，最大: {}字节", byteLength, properties.getMaxMessageBytes());
            throw new PushException("MESSAGE_TOO_LONG", "消息长度超限");
        }
    }

    /**
     * 发送消息
     */
    private void sendMessage(WeComMessageDTO message) {
        try {
            log.info("开始发送企业微信消息，URL: {}", properties.getWebhookUrl());

            String requestBody = JSON.toJSONString(message);
            log.debug("请求体: {}", requestBody);

            ResponseEntity<String> response = doSendRequest(requestBody);

            log.info("企业微信消息发送成功，响应: {}", response.getBody());

        } catch (Exception e) {
            log.error("发送企业微信消息失败", e);
            throw new PushException("SEND_FAILED", "发送消息失败: " + e.getMessage(), e);
        }
    }

    /**
     * 执行HTTP请求
     */
    private ResponseEntity<String> doSendRequest(String requestBody) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> request = new HttpEntity<>(requestBody, headers);

        return restTemplate.postForEntity(properties.getWebhookUrl(), request, String.class);
    }

    /**
     * 配置RestTemplate
     */
    private void configureRestTemplate() {
        org.springframework.http.client.SimpleClientHttpRequestFactory factory = 
            new org.springframework.http.client.SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(properties.getConnectTimeout());
        factory.setReadTimeout(properties.getReadTimeout());
        restTemplate.setRequestFactory(factory);
    }
}
