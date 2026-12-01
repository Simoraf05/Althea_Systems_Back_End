package com.altheasystems.backend.catalog.controller;

import com.altheasystems.backend.api.ApiResponse;
import com.altheasystems.backend.catalog.dto.CreateProductRequest;
import com.altheasystems.backend.catalog.dto.ProductResponse;
import com.altheasystems.backend.catalog.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/products")
public class AdminProductController {
    private final ProductService productService;

    public AdminProductController(ProductService productService)
    {
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(@Valid @RequestBody CreateProductRequest request)
    {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(productService.createProduct(request)));
    }
}
