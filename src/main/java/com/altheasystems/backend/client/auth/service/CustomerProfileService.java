package com.altheasystems.backend.client.auth.service;

import com.altheasystems.backend.shared.api.ApiException;
import com.altheasystems.backend.shared.audit.DatabaseAuditActor;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class CustomerProfileService {
    private final JdbcClient jdbc;
    private final DatabaseAuditActor auditActor;

    public CustomerProfileService(JdbcClient jdbc, DatabaseAuditActor auditActor) {
        this.jdbc = jdbc;
        this.auditActor = auditActor;
    }

    public Optional<CustomerProfile> findProfile(String uid) {
        return jdbc.sql("SELECT first_name, last_name, phone_num FROM customers WHERE firebase_uid = :uid")
                .param("uid", uid)
                .query((row, index) -> new CustomerProfile(
                        row.getString("first_name"), row.getString("last_name"), row.getString("phone_num")))
                .optional();
    }

    @Transactional
    public CustomerProfile create(String uid, String email, String firstName, String lastName, String phoneNum) {
        CustomerProfile profile = new CustomerProfile(firstName.strip(), lastName.strip(), phoneNum);
        auditActor.useEmail(email);
        int created = jdbc.sql("""
                INSERT INTO customers (firebase_uid, email, first_name, last_name, phone_num)
                VALUES (:uid, :email, :firstName, :lastName, :phoneNum)
                ON CONFLICT (firebase_uid) DO NOTHING
                """)
                .param("uid", uid)
                .param("email", email)
                .param("firstName", profile.firstName())
                .param("lastName", profile.lastName())
                .param("phoneNum", profile.phoneNum())
                .update();
        if (created == 0) {
            throw new ApiException(HttpStatus.CONFLICT, "CUSTOMER_PROFILE_ALREADY_EXISTS",
                    "Le profil client existe déjà.");
        }
        return profile;
    }

    @Transactional
    public CustomerProfile update(String uid, String email, String firstName, String lastName, String phoneNum) {
        CustomerProfile profile = new CustomerProfile(firstName.strip(), lastName.strip(), phoneNum);
        auditActor.useEmail(email);
        int updated = jdbc.sql("""
                UPDATE customers
                SET email = :email, first_name = :firstName, last_name = :lastName, phone_num = :phoneNum
                WHERE firebase_uid = :uid
                """)
                .param("uid", uid)
                .param("email", email)
                .param("firstName", profile.firstName())
                .param("lastName", profile.lastName())
                .param("phoneNum", profile.phoneNum())
                .update();
        if (updated == 0) {
            throw new ApiException(HttpStatus.NOT_FOUND, "CUSTOMER_PROFILE_NOT_FOUND",
                    "Le profil client est introuvable.");
        }
        return profile;
    }

    public record CustomerProfile(String firstName, String lastName, String phoneNum) {
    }
}
