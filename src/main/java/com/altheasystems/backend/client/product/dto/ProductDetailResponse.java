package com.altheasystems.backend.client.product.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductDetailResponse(
        UUID publicId,
        String name,
        String description,
        BigDecimal price,
        boolean available,
        UUID categoryPublicId
) {
}
