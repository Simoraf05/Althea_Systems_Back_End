package com.altheasystems.backend.backoffice.auth.service;

import com.altheasystems.backend.backoffice.auth.dto.BackofficeLoginRequest;
import com.altheasystems.backend.backoffice.auth.dto.BackofficeLoginResponse;
import com.altheasystems.backend.backoffice.auth.entity.BackofficeUser;
import com.altheasystems.backend.backoffice.auth.entity.Role;
import com.altheasystems.backend.backoffice.auth.repository.BackofficeUserRepository;
import com.altheasystems.backend.shared.api.ApiException;
import com.altheasystems.backend.shared.api.ApiResponse;
import com.altheasystems.backend.shared.audit.DatabaseAuditActor;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;

@Service
public class BackofficeAuthService {
    private static final Duration TOKEN_LIFETIME = Duration.ofMinutes(15);
    private static final Duration REFRESH_LIFETIME = Duration.ofDays(7);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final BackofficeUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final JdbcClient jdbc;
    private final DatabaseAuditActor auditActor;
    private final String fallBackPasswordHash;

    public BackofficeAuthService(BackofficeUserRepository userRepository,
                                 PasswordEncoder passwordEncoder,
                                 JwtEncoder jwtEncoder,
                                 JdbcClient jdbc,
                                 DatabaseAuditActor auditActor)
    {
        this.userRepository = userRepository;
        this.jwtEncoder = jwtEncoder;
        this.passwordEncoder = passwordEncoder;
        this.jdbc = jdbc;
        this.auditActor = auditActor;
        this.fallBackPasswordHash = passwordEncoder.encode("unused-login-placeholder");
    }

    @Transactional
    public ApiResponse<BackofficeLoginResponse> login(BackofficeLoginRequest request)
    {
        String email = request.email().strip().toLowerCase(Locale.ROOT);

        BackofficeUser user = userRepository.findByEmail(email).orElse(null);

        String passwordHash = user == null ? fallBackPasswordHash : user.getPasswordHash();
        boolean passwordMatches = passwordEncoder.matches(request.password(), passwordHash);

        if (user == null || !passwordMatches || !Boolean.TRUE.equals(user.getEnabled()))
        {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Identifiants invalides.");
        }

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        jdbc.sql("DELETE FROM backoffice_refresh_tokens WHERE user_id = :userId AND expires_at <= :now")
                .param("userId", user.getId())
                .param("now", now)
                .update();
        return issueTokens(user, now.plus(REFRESH_LIFETIME));
    }

    @Transactional
    public ApiResponse<BackofficeLoginResponse> refresh(String refreshToken) {
        var consumedToken = jdbc.sql("""
                DELETE FROM backoffice_refresh_tokens
                WHERE token_hash = :hash AND expires_at > clock_timestamp()
                RETURNING user_id, expires_at
                """)
                .param("hash", hashRefreshToken(refreshToken))
                .query((row, index) -> new ConsumedToken(
                        row.getLong("user_id"), row.getObject("expires_at", OffsetDateTime.class)))
                .optional()
                .orElseThrow(this::invalidRefreshToken);

        BackofficeUser user = userRepository.findById(consumedToken.userId())
                .filter(account -> Boolean.TRUE.equals(account.getEnabled()))
                .orElseThrow(this::invalidRefreshToken);
        return issueTokens(user, consumedToken.expiresAt());
    }

    private ApiResponse<BackofficeLoginResponse> issueTokens(BackofficeUser user, OffsetDateTime refreshExpiresAt) {
        Instant now = Instant.now();
        List<String> roles = user.getRoles().stream().map(Role::getName).toList();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("althea-backoffice")
                .subject(user.getPublicId().toString())
                .audience(List.of("althea-api"))
                .issuedAt(now)
                .expiresAt(now.plus(TOKEN_LIFETIME))
                .claim("email", user.getEmail())
                .claim("roles", roles)
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String accessToken = jwtEncoder.encode(JwtEncoderParameters.from(header, claims))
                .getTokenValue();

        byte[] randomBytes = new byte[32];
        RANDOM.nextBytes(randomBytes);
        String refreshToken = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
        auditActor.useEmail(user.getEmail());
        jdbc.sql("""
                INSERT INTO backoffice_refresh_tokens (token_hash, user_id, expires_at)
                VALUES (:hash, :userId, :expiresAt)
                """)
                .param("hash", hashRefreshToken(refreshToken))
                .param("userId", user.getId())
                .param("expiresAt", refreshExpiresAt)
                .update();
        return ApiResponse.ok(new BackofficeLoginResponse(accessToken, "Bearer", TOKEN_LIFETIME.toSeconds()),
                refreshToken);
    }

    private static String hashRefreshToken(String refreshToken) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(refreshToken.getBytes(StandardCharsets.US_ASCII));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    private ApiException invalidRefreshToken() {
        return new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_REFRESH_TOKEN",
                "Jeton de renouvellement invalide ou expiré.");
    }

    private record ConsumedToken(long userId, OffsetDateTime expiresAt) {
    }
}
