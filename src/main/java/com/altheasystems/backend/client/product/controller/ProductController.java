package com.altheasystems.backend.client.product.controller;

import com.altheasystems.backend.shared.api.ApiResponse;
import com.altheasystems.backend.shared.product.dto.ProductResponse;
import com.altheasystems.backend.client.product.dto.ProductDetailResponse;
import com.altheasystems.backend.shared.product.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/client/product")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService)
    {
        this.productService = productService;
    }

    @GetMapping("/list")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> listProducts()
    {
        return ResponseEntity.ok()
                .body(ApiResponse.ok(productService.getActiveProducts()));
    }

    @GetMapping("/get/{publicId}")
    public ApiResponse<ProductDetailResponse> getProduct(@PathVariable UUID publicId) {
        return ApiResponse.ok(productService.getActiveProduct(publicId));
    }
}
