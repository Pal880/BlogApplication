package com.mb.blog_application.dto;

/** Common wrapper for every API response. */
public record ResponseDTO<T>(
        boolean success,
        String message,
        T data,
        String error
) {
    public static <T> ResponseDTO<T> ok(String message, T data) {
        return new ResponseDTO<>(true, message, data, null);
    }

    public static <T> ResponseDTO<T> fail(String message, String error) {
        return new ResponseDTO<>(false, message, null, error);
    }
}