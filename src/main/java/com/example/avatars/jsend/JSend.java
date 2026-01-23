package com.example.avatars.jsend;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record JSend<T>(
        String status,
        T data,
        String message,
        Integer code
) {
    public static <T> JSend<T> success(T data) {
        return new JSend<>("success", data, null, null);
    }

    public static JSend<Object> success() {
        return new JSend<>("success", java.util.Map.of(), null, null);
    }

    public static <T> JSend<T> fail(T data) {
        return new JSend<>("fail", data, null, null);
    }

    public static JSend<Object> error(String message) {
        return new JSend<>("error", null, message, null);
    }

    public static <T> JSend<T> error(String message, Integer code, T data) {
        return new JSend<>("error", data, message, code);
    }
}
