package com.altheasystems.backend.shared.product.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductResponse(
        UUID publicId,
        String name,
        BigDecimal price,
        boolean available,
        UUID categoryPublicId
) {

}
