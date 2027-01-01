package com.altheasystems.backend.client.category.controller;

import com.altheasystems.backend.shared.api.ApiException;
import com.altheasystems.backend.shared.api.ApiResponse;
import com.altheasystems.backend.shared.product.dto.ProductResponse;
import com.altheasystems.backend.shared.category.repository.CategoryRepository;
import com.altheasystems.backend.shared.product.service.ProductService;
import com.altheasystems.backend.client.category.dto.GetCategoryResponse;
import com.altheasystems.backend.client.category.dto.ListCategoriesResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/client/categories")
public class CategoryController {

    private final CategoryRepository categoryRepository;
    private final ProductService productService;

    public CategoryController(
            CategoryRepository categoryRepository,
            ProductService productService
    )
    {
        this.categoryRepository = categoryRepository;
        this.productService= productService;
    }

    @GetMapping("/list")
    public ApiResponse<List<ListCategoriesResponse>> listCategories()
    {
        var productsByCategory = productService.getActiveProducts().stream()
                .collect(Collectors.groupingBy(ProductResponse::categoryPublicId));

        var categories = categoryRepository.findAllByOrderByNameAscIdAsc().stream()
                .map(category -> new ListCategoriesResponse(
                        category.getPublicId(),
                        category.getIconeCategory(),
                        category.getName(),
                        category.getSlug(),
                        productsByCategory.getOrDefault(category.getPublicId(), List.of()))
                ).toList();

        return  ApiResponse.ok(categories);
    }

    @GetMapping("/get/{publicId}")
    public ApiResponse<GetCategoryResponse> getCategory(@PathVariable UUID publicId) {
        var productsByCategory = productService.getActiveProducts().stream()
                .collect(Collectors.groupingBy(ProductResponse::categoryPublicId));

        var category = categoryRepository.findByPublicId(publicId)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "CATEGORY_NOT_FOUND",
                        "Catégorie introuvable."
                ));

        return ApiResponse.ok(new GetCategoryResponse(
                category.getPublicId(),
                category.getIconeCategory(),
                category.getName(),
                category.getSlug(),
                productsByCategory.getOrDefault(category.getPublicId(), List.of())
        ));
    }

}
