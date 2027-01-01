package com.altheasystems.backend.backoffice.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record BackofficeLoginResponse(
    String accessToken,
    String tokenType,
    Long expiresIn
) {
    @Override
    public String toString()
    {
        return "BackofficeLoginRequest[password=<masqué>, tokenType="+ tokenType + "expiresIn="+ expiresIn + "]";
    }
}
