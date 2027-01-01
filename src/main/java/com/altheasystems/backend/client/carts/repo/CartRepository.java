package com.altheasystems.backend.client.carts.repo;

import com.altheasystems.backend.client.carts.entity.Carts;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartRepository extends JpaRepository<Carts, Long> {
}
