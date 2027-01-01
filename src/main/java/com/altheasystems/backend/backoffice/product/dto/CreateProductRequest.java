package com.altheasystems.backend.backoffice.product.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateProductRequest(
        @NotNull @Positive Long categoryId,
        @NotBlank @Size(max = 64) String sku,
        @NotBlank @Size(max = 160) String name,
        String description,
        @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2)BigDecimal price,
        @NotNull @PositiveOrZero Integer stockQuantity
        )
{

}
