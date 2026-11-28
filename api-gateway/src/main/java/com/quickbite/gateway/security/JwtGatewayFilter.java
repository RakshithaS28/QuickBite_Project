
package com.quickbite.gateway.security;

import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import reactor.core.publisher.Mono;

@Component
public class JwtGatewayFilter
        implements org.springframework.cloud.gateway.filter.GlobalFilter, Ordered {

    private final SecretKey key;

    public JwtGatewayFilter(@Value("${jwt.secret}") String secret) {
        if (secret == null || secret.length() < 32) {
            throw new IllegalArgumentException(
                    "JWT secret must be at least 32 characters");
        }

        key = Keys.hmacShaKeyFor(
                secret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public Mono<Void> filter(
            ServerWebExchange ex,
            GatewayFilterChain chain) {

        String path = ex.getRequest().getURI().getPath();

        // Allow login and registration endpoints without a JWT
        if (path.startsWith("/api/auth/")) {
            return chain.filter(ex);
        }

        String header = ex.getRequest()
                .getHeaders()
                .getFirst(HttpHeaders.AUTHORIZATION);

     // No token: 401 Unauthorized
        if (header == null || !header.startsWith("Bearer ")) {
            return reject(ex, HttpStatus.UNAUTHORIZED);
        }
        try {
            String token = header.substring(7);

            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String userId = String.valueOf(claims.get("userId"));
            String role = String.valueOf(claims.get("role"));

            var request = ex.getRequest()
                    .mutate()
                    .header("X-User-Id", userId)
                    .header("X-User-Role", role)
                    .build();

            return chain.filter(
                    ex.mutate().request(request).build());

        } catch (Exception e) {
            // Invalid or expired token: 401 Unauthorized
            return reject(ex, HttpStatus.UNAUTHORIZED);
        }
    }

    private Mono<Void> reject(
            ServerWebExchange ex, HttpStatus status) {

        ex.getResponse().setStatusCode(status);
        return ex.getResponse().setComplete();
    }

    @Override
    public int getOrder() {
        return -10;
    }
}
