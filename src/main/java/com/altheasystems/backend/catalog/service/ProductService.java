package com.altheasystems.backend.catalog.service;

import com.altheasystems.backend.api.ApiException;
import com.altheasystems.backend.audit.DatabaseAuditActor;

import com.altheasystems.backend.catalog.dto.CreateProductRequest;
import com.altheasystems.backend.catalog.dto.ProductResponse;
import com.altheasystems.backend.catalog.entity.Category;
import com.altheasystems.backend.catalog.entity.Product;
import com.altheasystems.backend.catalog.repository.CategoryRepository;
import com.altheasystems.backend.catalog.repository.ProductRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {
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
    public ProductResponse createProduct(CreateProductRequest request)
    {
        auditActor.useAuthenticatedEmail();
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND, "CATEGORY_NOT_FOUND", "Catégorie introuvable."
                ));

        Product product = new Product();
        product.setCategory(category);
        product.setSku(request.sku().strip());
        product.setName(request.name().strip());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        product.setActive(true);

        Product saveProduct;

        try{
            saveProduct = productRepository.saveAndFlush(product);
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

        return toResponse(saveProduct);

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
