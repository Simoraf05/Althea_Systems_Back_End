package com.altheasystems.backend.backoffice.category.dto;

import com.altheasystems.backend.shared.product.dto.ProductResponse;

import java.time.Instant;
import java.util.List;

public record AdminCategoryResponse(
        Long id,
        String name,
        String slug,
        String iconeCategory,
        Instant createdAt,
        String createdBy,
        Instant updatedAt,
        String updatedBy,
        List<ProductResponse> products
) {
}
