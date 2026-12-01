package com.altheasystems.backend.security;

import com.altheasystems.backend.api.ApiException;
import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwtAudienceValidator;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.web.servlet.HandlerExceptionResolver;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Configuration
public class SecurityConfig {

    @Bean
    @Order(1)
    @ConditionalOnProperty("althea.firebase.project-id")
    SecurityFilterChain clientSecurityFilterChain(
            HttpSecurity http,
            @Value("${althea.firebase.project-id}") String projectId,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver exceptionResolver
    ) throws Exception {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(
                        "https://www.googleapis.com/service_accounts/v1/jwk/securetoken@system.gserviceaccount.com")
                .jwsAlgorithm(SignatureAlgorithm.RS256)
                .build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer("https://securetoken.google.com/" + projectId),
                new JwtAudienceValidator(projectId),
                new JwtClaimValidator<String>("sub", uid -> uid != null && !uid.isBlank() && uid.length() <= 128),
                new JwtClaimValidator<>("exp", expiration -> expiration != null)
        ));

        var createProfileEndpoint = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.POST, "/api/client/customer/signup");
        var updateProfileEndpoint = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.PUT, "/api/client/customer/update");
        return http
                .securityMatcher("/api/client/**")
                .csrf(csrf -> csrf.ignoringRequestMatchers(createProfileEndpoint, updateProfileEndpoint))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(createProfileEndpoint, updateProfileEndpoint).authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/client/customer/profile").authenticated()
                        .anyRequest().denyAll())
                .oauth2ResourceServer(resourceServer -> resourceServer
                        .authenticationEntryPoint(authenticationRequired(exceptionResolver))
                        .accessDeniedHandler(accessDenied(exceptionResolver))
                        .jwt(jwt -> jwt.decoder(decoder)))
                .build();
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            @Qualifier("handlerExceptionResolver") HandlerExceptionResolver exceptionResolver
    ) throws Exception {
        var loginEndpoint = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.POST, "/api/admin/auth/login");
        var refreshEndpoint = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.POST, "/api/admin/auth/refresh");
        var createProductEndpoint = PathPatternRequestMatcher.withDefaults()
                .matcher(HttpMethod.POST, "/api/admin/products");
        var authenticationRequired = authenticationRequired(exceptionResolver);
        var accessDenied = accessDenied(exceptionResolver);
        return http
                .csrf(csrf -> csrf.ignoringRequestMatchers(loginEndpoint, refreshEndpoint, createProductEndpoint))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint(authenticationRequired)
                        .accessDeniedHandler(accessDenied))
                .oauth2ResourceServer(resourceServer -> resourceServer
                        .authenticationEntryPoint(authenticationRequired)
                        .accessDeniedHandler(accessDenied)
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())))
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(loginEndpoint, refreshEndpoint).permitAll()
                        .requestMatchers(createProductEndpoint).hasRole("ADMIN")
                        .requestMatchers("/api/admin", "/api/admin/**").denyAll()
                        .requestMatchers(HttpMethod.GET, "/api/products", "/api/health")
                        .permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**", "/v3/api-docs.yaml")
                        .permitAll()
                        .anyRequest().denyAll()
                )
                .build();
    }

    private AuthenticationEntryPoint authenticationRequired(HandlerExceptionResolver exceptionResolver) {
        var bearerEntryPoint = new BearerTokenAuthenticationEntryPoint();
        return (request, response, exception) -> {
            bearerEntryPoint.commence(request, response, exception);
            exceptionResolver.resolveException(request, response, null,
                    new ApiException(HttpStatus.valueOf(response.getStatus()), "BEARER_AUTHENTICATION_FAILED",
                            "Un jeton Bearer valide est requis."));
        };
    }

    private AccessDeniedHandler accessDenied(HandlerExceptionResolver exceptionResolver) {
        var bearerAccessDenied = new BearerTokenAccessDeniedHandler();
        return (request, response, exception) -> {
            bearerAccessDenied.handle(request, response, exception);
            exceptionResolver.resolveException(request, response, null,
                    new ApiException(HttpStatus.FORBIDDEN, "ACCESS_DENIED", "Accès refusé."));
        };
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    SecretKey backofficeJwtKey(@Value("${ALTHEA_JWT_SECRET}") String secretBase64) {
        byte[] key = Base64.getDecoder().decode(secretBase64);

        if (key.length < 32) {
            throw new IllegalArgumentException("ALTHEA_JWT_SECRET doit contenir au moins 32 octets.");
        }

        return new SecretKeySpec(key, "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey backofficeJwtKey) {
        return NimbusJwtEncoder.withSecretKey(backofficeJwtKey).build();
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKey backofficeJwtKey) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(backofficeJwtKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer("althea-backoffice"),
                new JwtAudienceValidator("althea-api")
        ));
        return decoder;
    }

    private JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("roles");
        roles.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(roles);
        converter.setPrincipalClaimName("email");
        return converter;
    }
}
