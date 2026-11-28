package com.quickbite.gateway.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;

import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class JwtGatewayFilterTest {

    private static final String SECRET =
            "QuickBiteSuperSecretKeyForJWT2026VeryLongSecretKey123456789";

    private JwtGatewayFilter filter;
    private GatewayFilterChain chain;

    @BeforeEach
    void setUp() {

        filter = new JwtGatewayFilter(SECRET);

        chain = mock(GatewayFilterChain.class);

        when(chain.filter(any())).thenReturn(Mono.empty());
    }

    @Test
    void rejectsRequestWithoutBearerToken() {

        var exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/restaurants").build());

        filter.filter(exchange, chain).block();

        assertEquals(HttpStatus.UNAUTHORIZED,
                exchange.getResponse().getStatusCode());

        verify(chain, never()).filter(any());
    }

    @Test
    void rejectsInvalidToken() {

        var exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/orders")
                        .header("Authorization", "Bearer invalid-token")
                        .build());

        filter.filter(exchange, chain).block();

        assertEquals(HttpStatus.UNAUTHORIZED,
                exchange.getResponse().getStatusCode());
    }

    @Test
    void allowsAuthPathWithoutToken() {

        var exchange = MockServerWebExchange.from(
                MockServerHttpRequest.post("/api/auth/login").build());

        filter.filter(exchange, chain).block();

        verify(chain).filter(any());

        assertNull(exchange.getResponse().getStatusCode());
    }

    @Test
    void acceptsValidTokenAndForwardsUserClaims() {

        var key = Keys.hmacShaKeyFor(
                SECRET.getBytes(StandardCharsets.UTF_8));

        String token = Jwts.builder()
                .subject("user@example.com")
                .claim("userId", 42)
                .claim("role", "CUSTOMER")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(key)
                .compact();

        var exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/restaurants")
                        .header("Authorization", "Bearer " + token)
                        .build());

        when(chain.filter(any())).thenAnswer(inv -> {

            var forwarded =
                    (org.springframework.web.server.ServerWebExchange)
                            inv.getArgument(0);

            assertEquals("42",
                    forwarded.getRequest().getHeaders()
                            .getFirst("X-User-Id"));

            assertEquals("CUSTOMER",
                    forwarded.getRequest().getHeaders()
                            .getFirst("X-User-Role"));

            return Mono.empty();
        });

        filter.filter(exchange, chain).block();

        verify(chain).filter(any());
    }
}