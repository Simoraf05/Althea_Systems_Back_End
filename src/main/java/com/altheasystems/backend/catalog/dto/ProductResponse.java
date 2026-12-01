package com.altheasystems.backend.catalog.dto;

import java.util.UUID;
import java.math.BigDecimal;

public record ProductResponse(
        UUID publicId,
        String name,
        BigDecimal price,
        boolean available,
        UUID categoryPublicId
) {

}