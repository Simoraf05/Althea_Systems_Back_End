package com.altheasystems.backend.client.category.dto;

import com.altheasystems.backend.shared.product.dto.ProductResponse;

import java.util.List;
import java.util.UUID;

public record ListCategoriesResponse(
        UUID publicId,
        String iconeCategory,
        String name,
        String slug,
        List<ProductResponse> products
) {
}
