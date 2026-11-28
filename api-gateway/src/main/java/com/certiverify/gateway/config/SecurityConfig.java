
package com.certiverify.gateway.config;

import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
public class SecurityConfig {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(
            ServerHttpSecurity http) {

        return http
            .csrf(ServerHttpSecurity.CsrfSpec::disable)

            .authorizeExchange(exchanges -> exchanges

                .pathMatchers(
                    HttpMethod.POST,
                    "/auth/login",
                    "/auth/register"
                ).permitAll()

                .pathMatchers(
                    "/actuator/health",
                    "/actuator/info",
                    "/swagger-ui.html",
                    "/swagger-ui/**",
                    "/v3/api-docs",
                    "/v3/api-docs/**",
                    "/webjars/**",
                    "/auth/v3/api-docs",
                    "/applications/v3/api-docs",
                    "/certificates/v3/api-docs",
                    "/verifications/v3/api-docs"
                ).permitAll()

                .anyExchange().authenticated()
            )

            .oauth2ResourceServer(oauth2 ->
                oauth2.jwt(jwt -> {})
            )

            .build();
    }

    @Bean
    public ReactiveJwtDecoder jwtDecoder() {

        byte[] keyBytes =
            Base64.getDecoder().decode(jwtSecret);

        SecretKey secretKey =
            new SecretKeySpec(keyBytes, "HmacSHA256");

        NimbusReactiveJwtDecoder decoder =
            NimbusReactiveJwtDecoder
                .withSecretKey(secretKey)
                .macAlgorithm(
                    org.springframework.security.oauth2.jose.jws.MacAlgorithm.HS256
                )
                .build();

        decoder.setJwtValidator(
            JwtValidators.createDefault()
        );

        return decoder;
    }
}
