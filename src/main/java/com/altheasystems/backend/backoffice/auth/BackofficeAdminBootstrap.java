package com.altheasystems.backend.backoffice.auth;

import com.altheasystems.backend.shared.audit.DatabaseAuditActor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Component
public class BackofficeAdminBootstrap implements ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(BackofficeAdminBootstrap.class);

    private final JdbcClient jdbc;
    private final Environment environment;
    private final DatabaseAuditActor auditActor;

    public BackofficeAdminBootstrap(JdbcClient jdbc, Environment environment, DatabaseAuditActor auditActor) {
        this.jdbc = jdbc;
        this.environment = environment;
        this.auditActor = auditActor;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        String email = environment.getProperty("ALTHEA_BOOTSTRAP_ADMIN_EMAIL", "").strip()
                .toLowerCase(Locale.ROOT);
        String password = environment.getProperty("ALTHEA_BOOTSTRAP_ADMIN_PASSWORD", "");
        if (email.isEmpty() && password.isEmpty()) {
            return;
        }

        // Lock the role row so simultaneous application starts cannot both seed an admin.
        long roleId = jdbc.sql("SELECT id FROM roles WHERE name = 'ADMIN' FOR UPDATE")
                .query(Long.class).single();
        boolean adminExists = jdbc.sql("""
                SELECT EXISTS (SELECT 1 FROM backoffice_user_roles WHERE role_id = :roleId)
                """).param("roleId", roleId).query(Boolean.class).single();
        if (adminExists) {
            return;
        }

        if (email.length() > 254 || !email.matches("[^@\\s]+@[^@\\s]+")) {
            throw new IllegalStateException("Set ALTHEA_BOOTSTRAP_ADMIN_EMAIL to a valid email address");
        }
        if (password.isBlank() || password.codePointCount(0, password.length()) < 12
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException(
                    "Set ALTHEA_BOOTSTRAP_ADMIN_PASSWORD to at least 12 characters and at most 72 UTF-8 bytes");
        }

        auditActor.useEmail(email);
        String hash = PasswordEncoderFactories.createDelegatingPasswordEncoder().encode(password);
        long userId = jdbc.sql("""
                INSERT INTO backoffice_users (email, password_hash)
                VALUES (:email, :hash)
                ON CONFLICT (email) DO NOTHING
                RETURNING id
                """)
                .param("email", email)
                .param("hash", hash)
                .query(Long.class)
                .optional()
                .orElseThrow(() -> new IllegalStateException(
                        "The bootstrap email already belongs to a back-office account"));

        jdbc.sql("INSERT INTO backoffice_user_roles (user_id, role_id) VALUES (:userId, :roleId)")
                .param("userId", userId)
                .param("roleId", roleId)
                .update();
        logger.info("Initial back-office administrator created");
    }
}
