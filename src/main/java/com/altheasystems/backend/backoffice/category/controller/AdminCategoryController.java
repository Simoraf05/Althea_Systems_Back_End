package com.altheasystems.backend.backoffice.category.controller;

import com.altheasystems.backend.backoffice.category.dto.AdminCategoryRequest;
import com.altheasystems.backend.backoffice.category.dto.AdminCategoryResponse;
import com.altheasystems.backend.backoffice.category.service.AdminCategoryService;
import com.altheasystems.backend.shared.api.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/category")
public class AdminCategoryController {
    private final AdminCategoryService categoryService;

    public AdminCategoryController(AdminCategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping("/add")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AdminCategoryResponse> add(@Valid @RequestBody AdminCategoryRequest request) {
        return ApiResponse.ok(categoryService.create(request));
    }

    @GetMapping("/list")
    public ApiResponse<List<AdminCategoryResponse>> list() {
        return ApiResponse.ok(categoryService.list());
    }

    @GetMapping("/get/{id}")
    public ApiResponse<AdminCategoryResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(categoryService.get(id));
    }

    @PutMapping("/update/{id}")
    public ApiResponse<AdminCategoryResponse> update(
            @PathVariable Long id, @Valid @RequestBody AdminCategoryRequest request
    ) {
        return ApiResponse.ok(categoryService.update(id, request));
    }

    @DeleteMapping("/delete/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return ApiResponse.ok(null);
    }
}
