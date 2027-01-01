package com.altheasystems.backend.shared.product.repository;

import com.altheasystems.backend.shared.product.entity.Product;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, Long> {
    @EntityGraph(attributePaths = "category")
    List<Product> findByActiveTrueOrderByIdAsc();

    @EntityGraph(attributePaths = "category")
    Optional<Product> findByPublicIdAndActiveTrue(UUID publicId);

    @Modifying
    @Query("delete from Product product where product.id = :id")
    int deleteProductById(@Param("id") Long id);

    @Override
    @EntityGraph(attributePaths = "category")
    Page<Product> findAll(Pageable pageable);
}
