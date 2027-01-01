package com.altheasystems.backend.backoffice.category.dto;

import com.altheasystems.backend.shared.product.dto.ProductResponse;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record AdminCategoryRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 140) String slug,
        @Size(max = 255) String iconeCategory,
        List<ProductResponse> products
) {
}
