package com.altheasystems.backend.backoffice.category.service;

import com.altheasystems.backend.backoffice.category.dto.AdminCategoryRequest;
import com.altheasystems.backend.backoffice.category.dto.AdminCategoryResponse;
import com.altheasystems.backend.shared.api.ApiException;
import com.altheasystems.backend.shared.audit.DatabaseAuditActor;
import com.altheasystems.backend.shared.category.entity.Category;
import com.altheasystems.backend.shared.category.repository.CategoryRepository;
import com.altheasystems.backend.shared.product.dto.ProductResponse;
import com.altheasystems.backend.shared.product.service.ProductService;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminCategoryService {
    private final CategoryRepository categoryRepository;
    private final DatabaseAuditActor auditActor;
    private ProductService productService;

    public AdminCategoryService(CategoryRepository categoryRepository, DatabaseAuditActor auditActor,ProductService productService) {
        this.categoryRepository = categoryRepository;
        this.auditActor = auditActor;
        this.productService = productService;
    }

    @Transactional(readOnly = true)
    public List<AdminCategoryResponse> list() {
        return categoryRepository.findAllByOrderByNameAscIdAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AdminCategoryResponse get(Long id) {
        return toResponse(findCategory(id));
    }

    @Transactional
    public AdminCategoryResponse create(AdminCategoryRequest request) {
        auditActor.useAuthenticatedEmail();
        return save(new Category(), request);
    }

    @Transactional
    public AdminCategoryResponse update(Long id, AdminCategoryRequest request) {
        auditActor.useAuthenticatedEmail();
        return save(findCategory(id), request);
    }

    @Transactional
    public void delete(Long id) {
        auditActor.useAuthenticatedEmail();
        try {
            if (categoryRepository.deleteCategoryById(id) == 0) {
                throw categoryNotFound();
            }
        } catch (DataIntegrityViolationException exception) {
            if (exception.getCause() instanceof ConstraintViolationException violation
                    && "products_category_id_fkey".equals(violation.getConstraintName())) {
                throw new ApiException(HttpStatus.CONFLICT, "CATEGORY_IN_USE",
                        "Cette catégorie contient encore des produits.", exception);
            }
            throw exception;
        }
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id).orElseThrow(this::categoryNotFound);
    }

    private ApiException categoryNotFound() {
        return new ApiException(HttpStatus.NOT_FOUND, "CATEGORY_NOT_FOUND", "Catégorie introuvable.");
    }

    private AdminCategoryResponse save(Category category, AdminCategoryRequest request) {
        category.setName(request.name().strip());
        category.setSlug(request.slug().strip());
        category.setIconeCategory(request.iconeCategory());

        try {
            return toResponse(categoryRepository.saveAndFlush(category));
        } catch (DataIntegrityViolationException exception) {
            if (exception.getCause() instanceof ConstraintViolationException violation
                    && "categories_slug_key".equals(violation.getConstraintName())) {
                throw new ApiException(HttpStatus.CONFLICT, "CATEGORY_SLUG_CONFLICT",
                        "Ce slug est déjà utilisé.", exception);
            }
            throw exception;
        }
    }

    private AdminCategoryResponse toResponse(Category category) {
        var productsByCategory = productService.getActiveProducts().stream()
                .collect(Collectors.groupingBy(ProductResponse::categoryPublicId));
        return new AdminCategoryResponse(category.getId(), category.getName(), category.getSlug(),
                category.getIconeCategory(), category.getCreatedAt(), category.getCreatedBy(),
                category.getUpdatedAt(), category.getUpdatedBy(), productsByCategory.getOrDefault(category.getPublicId(), List.of()));
    }
}
