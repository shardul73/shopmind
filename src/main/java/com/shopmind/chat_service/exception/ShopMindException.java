package com.shopmind.chat_service.exception;

import org.springframework.http.HttpStatus;
import lombok.Getter;

@Getter
public class ShopMindException extends RuntimeException {

    private final HttpStatus status;
    private final String errorCode;

    public ShopMindException(String message, HttpStatus status, String errorCode) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }
}