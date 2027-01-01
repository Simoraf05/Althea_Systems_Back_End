package com.altheasystems.backend.client.carts.controller;

import com.altheasystems.backend.client.carts.dto.CartResponse;
import com.altheasystems.backend.client.carts.repo.CartRepository;
import com.altheasystems.backend.client.carts.service.CartService;
import com.altheasystems.backend.shared.api.ApiException;
import com.altheasystems.backend.shared.api.ApiResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/client/cart")
@ConditionalOnProperty("althea.firebase.project-id")
public class CartController {
    private final CartService cartService;

    public CartController(CartService cartService)
    {
        this.cartService = cartService;
    }

    @PostMapping("/get")
    public ApiResponse<CartResponse> getCart(@AuthenticationPrincipal Jwt jwt)
    {
        if(!Boolean.TRUE.equals(jwt.getClaimAsBoolean("email_verified")))
        {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "EMAIL_NOT_VERIFIED",
                    "Confirme ton adresse e-mail."
            );
        }
        return ApiResponse.ok(cartService.getCart(jwt.getSubject()));
    }
}
