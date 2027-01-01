package com.altheasystems.backend.shared.audit;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Component
@Transactional(propagation = Propagation.MANDATORY)
public class DatabaseAuditActor {

    private final JdbcClient jdbc;

    public DatabaseAuditActor(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void useAuthenticatedEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        // The back-office principal name must be the verified account email.
        String email = authentication.getName();
        if (email == null || email.length() > 254 || !email.matches("[^@\\s]+@[^@\\s]+")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Missing authenticated account email");
        }
        useEmail(email);
    }

    public void useEmail(String email) {
        jdbc.sql("SELECT set_config('althea.actor_email', :email, true)")
                .param("email", email)
                .query(String.class)
                .single();
    }
}
