package com.altheasystems.backend.backoffice.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record BackofficeLoginRequest(
        @NotBlank @Email String email,
        @NotBlank String password
) {
    @Override
    public String toString()
    {
        return "BackofficeLoginRequest[password=<masqué>]";
    }
}
