package com.altheasystems.backend.account.controller;

import com.altheasystems.backend.account.dto.BackofficeLoginRequest;
import com.altheasystems.backend.account.dto.BackofficeLoginResponse;
import com.altheasystems.backend.account.dto.BackofficeRefreshRequest;
import com.altheasystems.backend.account.service.BackofficeAuthService;
import com.altheasystems.backend.api.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/auth")
public class BackofficeAuthController {
    private final BackofficeAuthService authService;

    public BackofficeAuthController(BackofficeAuthService authService)
    {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<BackofficeLoginResponse>> login(
            @Valid @RequestBody BackofficeLoginRequest request
    )
    {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<BackofficeLoginResponse>> refresh(
            @Valid @RequestBody BackofficeRefreshRequest request
    ) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(authService.refresh(request.refreshToken()));
    }
}
