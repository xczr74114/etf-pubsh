package com.fanlab.push.infrastructure.wechat.exception;

/**
 * 推送异常类
 */
public class PushException extends RuntimeException {

    /**
     * 错误码
     */
    private final String errorCode;

    /**
     * 错误信息
     */
    private final String errorMessage;

    public PushException(String message) {
        super(message);
        this.errorCode = "PUSH_ERROR";
        this.errorMessage = message;
    }

    public PushException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.errorMessage = message;
    }

    public PushException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "PUSH_ERROR";
        this.errorMessage = message;
    }

    public PushException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.errorMessage = message;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
