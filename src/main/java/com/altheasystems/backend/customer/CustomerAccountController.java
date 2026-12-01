package com.altheasystems.backend.customer;

import com.altheasystems.backend.api.ApiException;
import com.altheasystems.backend.api.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@ConditionalOnProperty("althea.firebase.project-id")
public class CustomerAccountController {
    private final CustomerProfileService profiles;

    public CustomerAccountController(CustomerProfileService profiles) {
        this.profiles = profiles;
    }

    @GetMapping("/api/client/customer/profile")
    public ResponseEntity<ApiResponse<CustomerIdentity>> getProfile(@AuthenticationPrincipal Jwt jwt) {
        String email = verifiedEmail(jwt);
        var profile = profiles.findProfile(jwt.getSubject()).orElse(null);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(profileResponse(jwt.getSubject(), email, profile));
    }

    @PostMapping("/api/client/customer/signup")
    public ResponseEntity<ApiResponse<CustomerIdentity>> createProfile(
            @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CustomerProfileRequest request
    ) {
        String email = verifiedEmail(jwt);
        var profile = profiles.create(jwt.getSubject(), email, request.firstName(), request.lastName(), request.phoneNum());
        return ResponseEntity.created(URI.create("/api/client/customer/profile"))
                .cacheControl(CacheControl.noStore())
                .body(profileResponse(jwt.getSubject(), email, profile));
    }

    @PutMapping("/api/client/customer/update")
    public ResponseEntity<ApiResponse<CustomerIdentity>> updateProfile(
            @AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CustomerProfileRequest request
    ) {
        String email = verifiedEmail(jwt);
        var profile = profiles.update(jwt.getSubject(), email, request.firstName(), request.lastName(), request.phoneNum());
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(profileResponse(jwt.getSubject(), email, profile));
    }

    private String verifiedEmail(Jwt jwt) {
        String email = jwt.getClaimAsString("email");
        if (!Boolean.TRUE.equals(jwt.getClaimAsBoolean("email_verified")) || email == null || email.isBlank()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "EMAIL_NOT_VERIFIED", "Confirme ton adresse e-mail.");
        }
        if (email.length() > 254) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID_EMAIL", "L'adresse e-mail dépasse 254 caractères.");
        }
        return email;
    }

    private ApiResponse<CustomerIdentity> profileResponse(
            String uid, String email, CustomerProfileService.CustomerProfile profile
    ) {
        return ApiResponse.ok(new CustomerIdentity(uid, email, true,
                profile == null ? null : profile.firstName(),
                profile == null ? null : profile.lastName(),
                profile == null ? null : profile.phoneNum()));
    }

    public record CustomerProfileRequest(
            @NotBlank @Size(max = 100) String firstName,
            @NotBlank @Size(max = 100) String lastName,
            @NotBlank @Pattern(regexp = "[0-9]{10}") String phoneNum
    ) {
    }

    public record CustomerIdentity(String uid, String email, boolean emailVerified, String firstName, String lastName, String phoneNum) {
    }
}
