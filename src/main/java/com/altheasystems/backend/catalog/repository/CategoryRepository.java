package com.altheasystems.backend.catalog.repository;

import com.altheasystems.backend.catalog.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
