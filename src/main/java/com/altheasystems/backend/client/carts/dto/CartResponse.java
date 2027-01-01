package com.altheasystems.backend.client.carts.dto;

import com.altheasystems.backend.shared.entity.Customer;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CartResponse(
        List<Item> items,
        BigDecimal total
) {
        public record Item(
                UUID productId,
                String name,
                BigDecimal unityPrice,
                int quantity,
                boolean available
        )
        { }
}