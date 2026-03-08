package com.fanlab.push.infrastructure.wechat.dto;

import lombok.Data;

/**
 * 企业微信消息DTO
 */
@Data
public class WeComMessageDTO {

    /**
     * 消息类型
     */
    private String msgtype;

    /**
     * Markdown内容
     */
    private WeComMarkdownDTO markdown;

    public WeComMessageDTO() {
        this.msgtype = "markdown";
    }

    public WeComMessageDTO(String content) {
        this.msgtype = "markdown";
        this.markdown = new WeComMarkdownDTO(content);
    }

    /**
     * Markdown内容DTO
     */
    @Data
    public static class WeComMarkdownDTO {

        /**
         * Markdown文本内容
         */
        private String content;

        public WeComMarkdownDTO() {
        }

        public WeComMarkdownDTO(String content) {
            this.content = content;
        }
    }
}
