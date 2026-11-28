package com.quickbite.auth.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private final Key key;
    public JwtService(@Value("${jwt.secret}") String secret){
        if(secret.length()<32) throw new IllegalArgumentException("JWT_SECRET must be at least 32 characters");
        key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
    public String generate(Long id,String email,String role){
        return Jwts.builder().subject(email).claim("userId",id).claim("role",role)
            .issuedAt(new Date()).expiration(new Date(System.currentTimeMillis()+1000L*60*60*24))
            .signWith(key).compact();
    }
}
