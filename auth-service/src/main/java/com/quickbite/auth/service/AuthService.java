package com.quickbite.auth.service;

import com.quickbite.auth.dto.AuthDtos.*;
import com.quickbite.auth.entity.*;
import com.quickbite.auth.repository.UserRepository;
import com.quickbite.auth.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository repo; private final PasswordEncoder encoder; private final JwtService jwt;
    public AuthService(UserRepository repo,PasswordEncoder encoder,JwtService jwt){this.repo=repo;this.encoder=encoder;this.jwt=jwt;}
    public AuthResponse register(RegisterRequest r){
        if(repo.existsByEmail(r.email())) throw new IllegalArgumentException("Email already registered");
        Role role;
        try { role=Role.valueOf((r.role()==null?"CUSTOMER":r.role()).toUpperCase()); } catch(Exception e){ role=Role.CUSTOMER; }
        User u=new User(r.email().toLowerCase(),r.name(),encoder.encode(r.password()),role); repo.save(u);
        return new AuthResponse(jwt.generate(u.getId(),u.getEmail(),u.getRole().name()),u.getId(),u.getName(),u.getEmail(),u.getRole().name());
    }
    public AuthResponse login(LoginRequest r){
        User u=repo.findByEmail(r.email().toLowerCase()).orElseThrow(()->new IllegalArgumentException("Invalid email or password"));
        if(!encoder.matches(r.password(),u.getPassword())) throw new IllegalArgumentException("Invalid email or password");
        return new AuthResponse(jwt.generate(u.getId(),u.getEmail(),u.getRole().name()),u.getId(),u.getName(),u.getEmail(),u.getRole().name());
    }
}
