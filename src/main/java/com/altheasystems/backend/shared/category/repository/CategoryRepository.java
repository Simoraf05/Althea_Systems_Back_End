package com.altheasystems.backend.shared.category.repository;

import com.altheasystems.backend.shared.category.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findAllByOrderByNameAscIdAsc();

    Optional<Category> findByPublicId(UUID publicId);

    @Modifying
    @Query("delete from Category category where category.id = :id")
    int deleteCategoryById(@Param("id") Long id);
}
