package com.altheasystems.backend.catalog.controller;

import com.altheasystems.backend.api.ApiResponse;
import com.altheasystems.backend.catalog.dto.ProductResponse;
import com.altheasystems.backend.catalog.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("api/products")
public class ProductController {
    private ProductService productService;

    public ProductController(ProductService productService)
    {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getProducts()
    {
        return ResponseEntity.ok()
                .body(ApiResponse.ok(productService.getActiveProducts()));
    }

}
