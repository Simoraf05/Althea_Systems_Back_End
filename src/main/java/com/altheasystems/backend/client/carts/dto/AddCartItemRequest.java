package com.altheasystems.backend.client.carts.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record AddCartItemRequest(
        @NotNull UUID productPublicId,
        @NotNull @Positive Integer quantity
) {
}
