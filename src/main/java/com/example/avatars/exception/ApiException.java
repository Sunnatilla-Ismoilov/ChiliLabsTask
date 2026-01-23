package com.example.avatars.exception;

import org.springframework.http.HttpStatus;

public class ApiException extends RuntimeException {
    private final HttpStatus status;
    private final String jsendStatus; // "fail" or "error"
    private final Object data;
    private final Integer code;

    public ApiException(HttpStatus status, String jsendStatus, String message, Object data, Integer code) {
        super(message);
        this.status = status;
        this.jsendStatus = jsendStatus;
        this.data = data;
        this.code = code;
    }

    public static ApiException fail(HttpStatus status, String message, Object data) {
        return new ApiException(status, "fail", message, data, null);
    }

    public static ApiException error(HttpStatus status, String message, Object data, Integer code) {
        return new ApiException(status, "error", message, data, code);
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getJsendStatus() {
        return jsendStatus;
    }

    public Object getData() {
        return data;
    }

    public Integer getCode() {
        return code;
    }
}
