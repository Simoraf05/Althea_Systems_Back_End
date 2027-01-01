package com.altheasystems.backend.shared.product.service;

import com.altheasystems.backend.shared.api.ApiException;
import com.altheasystems.backend.shared.audit.DatabaseAuditActor;

import com.altheasystems.backend.backoffice.product.dto.CreateProductRequest;
import com.altheasystems.backend.backoffice.product.dto.AdminProductResponse;
import com.altheasystems.backend.client.product.dto.ProductDetailResponse;
import com.altheasystems.backend.shared.product.dto.ProductResponse;
import com.altheasystems.backend.shared.category.entity.Category;
import com.altheasystems.backend.shared.product.entity.Product;
import com.altheasystems.backend.shared.category.repository.CategoryRepository;
import com.altheasystems.backend.shared.product.repository.ProductRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class ProductService {
    private static final Set<String> PRODUCT_SORT_FIELDS = Set.of(
            "id", "publicId", "category.id", "category.publicId", "sku", "name",
            "description", "price", "stockQuantity", "active");
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final DatabaseAuditActor auditActor;

    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            DatabaseAuditActor auditActor
    )
    {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.auditActor = auditActor;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getActiveProducts()
    {
        return productRepository.findByActiveTrueOrderByIdAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public AdminProductResponse createProduct(CreateProductRequest request)
    {
        auditActor.useAuthenticatedEmail();
        Product product = new Product();
        applyProductFields(product, request);
        product.setActive(true);
        return toAdminResponse(saveProduct(product));
    }

    @Transactional(readOnly = true)
    public ProductDetailResponse getActiveProduct(UUID publicId) {
        Product product = productRepository.findByPublicIdAndActiveTrue(publicId)
                .orElseThrow(this::productNotFound);
        return new ProductDetailResponse(product.getPublicId(), product.getName(), product.getDescription(),
                product.getPrice(), product.getStockQuantity() > 0, product.getCategory().getPublicId());
    }

    @Transactional(readOnly = true)
    public Page<AdminProductResponse> getAdminProducts(Pageable pageable) {
        Sort sort = pageable.getSort();
        if (sort.stream().anyMatch(order -> !PRODUCT_SORT_FIELDS.contains(order.getProperty()))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_PRODUCT_SORT", "Champ de tri invalide.");
        }
        if (sort.getOrderFor("id") == null) {
            sort = sort.and(Sort.by("id"));
        }
        return productRepository.findAll(PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort))
                .map(this::toAdminResponse);
    }

    @Transactional(readOnly = true)
    public AdminProductResponse getAdminProduct(Long id) {
        return toAdminResponse(findProduct(id));
    }

    @Transactional
    public AdminProductResponse updateProduct(Long id, CreateProductRequest request) {
        auditActor.useAuthenticatedEmail();
        Product product = findProduct(id);
        applyProductFields(product, request);
        return toAdminResponse(saveProduct(product));
    }

    @Transactional
    public void doDisableProduct(Long id) {
        auditActor.useAuthenticatedEmail();
        findProduct(id).setActive(false);
    }

    @Transactional
    public void doActifProduct(Long id) {
        auditActor.useAuthenticatedEmail();
        findProduct(id).setActive(true);
    }

    @Transactional
    public void deleteProduct(Long id) {
        auditActor.useAuthenticatedEmail();
        if (productRepository.deleteProductById(id) == 0) {
            throw productNotFound();
        }
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id).orElseThrow(this::productNotFound);
    }

    private ApiException productNotFound() {
        return new ApiException(HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND", "Produit introuvable.");
    }

    private void applyProductFields(Product product, CreateProductRequest request) {
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND, "CATEGORY_NOT_FOUND", "Catégorie introuvable."
                ));

        product.setCategory(category);
        product.setSku(request.sku().strip());
        product.setName(request.name().strip());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
    }

    private Product saveProduct(Product product) {
        try {
            return productRepository.saveAndFlush(product);
        } catch (DataIntegrityViolationException exception)
        {
            if(exception.getMostSpecificCause() != null
                && exception.getCause() instanceof ConstraintViolationException violation
                && "products_sku_key".equals(violation.getConstraintName()))
            {
                throw new ApiException(
                        HttpStatus.CONFLICT, "PRODUCT_SKU_CONFLICT", "Ce SKU est déjà utilisé.", exception
                );
            }
            throw  exception;
        }

    }

    private AdminProductResponse toAdminResponse(Product product) {
        return new AdminProductResponse(
                product.getId(),
                product.getCategory().getId(),
                product.getSku(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getActive(),
                product.getCreatedAt(),
                product.getCreatedBy(),
                product.getUpdatedAt(),
                product.getUpdatedBy()
        );
    }

    private ProductResponse toResponse(Product product)
    {
        return new ProductResponse(
                product.getPublicId(),
                product.getName(),
                product.getPrice(),
                product.getStockQuantity() > 0,
                product.getCategory().getPublicId()
        );
    }
}
