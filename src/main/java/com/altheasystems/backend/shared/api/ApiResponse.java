package com.altheasystems.backend.shared.api;

public record ApiResponse<T>(String responseCode, String responseMsg, String refreshToken, T data) {
    public static <T> ApiResponse<T> ok(T data) {
        return ok(data, null);
    }

    public static <T> ApiResponse<T> ok(T data, String refreshToken) {
        return new ApiResponse<>("0000", "OK", refreshToken, data);
    }

    @Override
    public String toString() {
        return "ApiResponse[responseCode=" + responseCode + "]";
    }
}
