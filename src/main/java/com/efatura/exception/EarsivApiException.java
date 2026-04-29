package com.efatura.exception;

import lombok.Getter;

import java.util.Map;

@Getter
public class EarsivApiException extends RuntimeException {

    private final Map<String, Object> responseData;

    public EarsivApiException(String message, Map<String, Object> responseData) {
        super(message);
        this.responseData = responseData;
    }
}
