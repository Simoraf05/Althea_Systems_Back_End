package com.altheasystems.backend.client.carts.service;

import com.altheasystems.backend.client.carts.dto.CartResponse;
import com.altheasystems.backend.shared.api.ApiException;
import com.altheasystems.backend.shared.audit.DatabaseAuditActor;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class CartService {

    private final JdbcClient jdbc;
    private final DatabaseAuditActor auditActor;

    public CartService(JdbcClient jdbc,DatabaseAuditActor auditActor)
    {
        this.jdbc= jdbc;
        this.auditActor = auditActor;
    }

    public CartResponse getCart(String firebaseUid)
    {
        Long customerId = jdbc.sql(
               """
                SELECT id FROM customers WHERE firebase_uid = :uid         
               """
        )
                .param("uid", firebaseUid)
                .query(Long.class)
                .optional()
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "CUSTOMER_PROFILE_NOT_FOUND",
                        "Profil client introuvable."
                ));

        var items = jdbc.sql(
                """
                SELECT p.public_id, p.name, p.price, ci.quantity,
                p.active AND p.stock_quantity >= ci.quantity AS available
                FROM carts c
                JOIN cart_items AS ci ON ci.cart_id = c.id
                JOIN products AS p ON p.id = ci.product_id
                WHERE c.customer_id = :customerId
                ORDER BY c.id
                """
        )
                .param("customerId", customerId)
                .query((row, rowNum) -> new CartResponse.Item(
                        row.getObject("public_id", UUID.class),
                        row.getString("name"),
                        row.getBigDecimal("price"),
                        row.getInt("quantity"),
                        row.getBoolean("available")
                ))
                .list();

        BigDecimal total = items.stream()
                .filter(CartResponse.Item::available)
                .map(item -> item.unityPrice().multiply(BigDecimal.valueOf(item.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(items, total);
    }

    /*
    public CartResponse addCart(String firebaseUid, String email, UUID productPublicId, int quantity)
    {
        Long customerId = jdbc.sql(
                        """
                         SELECT id FROM customers WHERE firebase_uid = :uid         
                        """
                )
                .param("uid", firebaseUid)
                .query(Long.class)
                .optional()
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "CUSTOMER_PROFILE_NOT_FOUND",
                        "Profil client introuvable."
                ));

        var products = jdbc.sql("""
                SELECT id, active, stock_quantity
                from products
                WHERE public_id = :publicId
                FOR SHARE
                """)
                .param("productId", productPublicId)
                .query((row, rowNum) -> new CartProduct(
                        row.getLong("id"),
                        row.getBoolean("active"),
                        row.getInt("stock_quantity")
                ))
                .optional()
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND", "Produit introuvable."
                ));

        if (!products.active())
        {
            throw new ApiException(HttpStatus.CONFLICT, "PRODUCT_UNAVAILABLE", "Ce Produit est indisponible");
        }

        if (quantity > products.stock())
        {
            throw insufficentStock();
        }

        auditActor.useEmail(email);

        jdbc.sql("""
                INSERT INTO carts (customer_id)
                VALUES (:customerId)
                ON CONFLICT (customer_id) DO NOTHING
                """)
                .param("customerId", customerId)
                .update();

        jdbc.sql("""
                INSERT INTO cart_items (cart_id, product_id, quantity)
                SELECT id, :productId, :quantity
                FROM carts
                WHERE customer_id = :customerId
                ON CONFLICT (cart_id, product_id)
                """)


    }

    private record CartProduct(Long id, Boolean active, int stock)
    {

    }

     */
}
