package com.altheasystems.backend.backoffice.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record BackofficeRefreshRequest(
        @NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{43}") String refreshToken
) {
    @Override
    public String toString() {
        return "BackofficeRefreshRequest[refreshToken=<redacted>]";
    }
}
