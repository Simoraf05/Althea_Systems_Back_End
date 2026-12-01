package com.altheasystems.backend.account.repository;

import com.altheasystems.backend.account.entity.BackofficeUser;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface BackofficeUserRepository extends JpaRepository<BackofficeUser, Long> {
    @EntityGraph(attributePaths = "roles")
    Optional<BackofficeUser> findByEmail(String email);
}