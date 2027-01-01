package com.altheasystems.backend.backoffice.product.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record AdminProductResponse(
        Long id,
        Long categoryId,
        String sku,
        String name,
        String description,
        BigDecimal price,
        int stockQuantity,
        boolean active,
        Instant createdAt,
        String createdBy,
        Instant updatedAt,
        String updatedBy
) {
}
