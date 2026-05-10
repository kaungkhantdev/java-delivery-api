package com.delivery.api.shared.exception;

import lombok.Getter;

@Getter
public class AppException extends RuntimeException {

    private final ErrorCode errorCode;

    public AppException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public AppException(ErrorCode errorCode, String customMessage) {
        super(customMessage);
        this.errorCode = errorCode;
    }

    public static AppException of(ErrorCode errorCode) {
        return new AppException(errorCode);
    }

    public static AppException of(ErrorCode errorCode, Object... args) {
        return new AppException(errorCode, errorCode.formatMessage(args));
    }
}
