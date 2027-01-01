package com.altheasystems.backend.backoffice.product.controller;

import com.altheasystems.backend.shared.api.ApiResponse;
import com.altheasystems.backend.backoffice.product.dto.AdminProductResponse;
import com.altheasystems.backend.backoffice.product.dto.CreateProductRequest;
import com.altheasystems.backend.shared.product.service.ProductService;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminProductController {
    private final ProductService productService;

    public AdminProductController(ProductService productService)
    {
        this.productService = productService;
    }

    @PostMapping("/product/add")
    public ResponseEntity<ApiResponse<AdminProductResponse>> addProduct(@Valid @RequestBody CreateProductRequest request)
    {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(productService.createProduct(request)));
    }

    @GetMapping("/product/list")
    public ApiResponse<PagedModel<AdminProductResponse>> listProducts(
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable
    ) {
        return ApiResponse.ok(new PagedModel<>(productService.getAdminProducts(pageable)));
    }

    @GetMapping("/product/get/{id}")
    public ApiResponse<AdminProductResponse> getProduct(@PathVariable Long id) {
        return ApiResponse.ok(productService.getAdminProduct(id));
    }

    @PutMapping("/product/update/{id}")
    public ApiResponse<AdminProductResponse> updateProduct(
            @PathVariable Long id, @Valid @RequestBody CreateProductRequest request
    ) {
        return ApiResponse.ok(productService.updateProduct(id, request));
    }

    @PostMapping("/product/doDisable/{id}")
    public ApiResponse<AdminProductResponse> doDisableProduct(@PathVariable Long id) {
        productService.doDisableProduct(id);
        return ApiResponse.ok(productService.getAdminProduct(id));
    }

    @PostMapping("/product/doActif/{id}")
    public ApiResponse<AdminProductResponse> doActifProduct(@PathVariable Long id) {
        productService.doActifProduct(id);
        return ApiResponse.ok(productService.getAdminProduct(id));
    }

    @DeleteMapping("/product/delete/{id}")
    public ApiResponse<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ApiResponse.ok(null);
    }
}
