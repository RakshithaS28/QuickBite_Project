package com.quickbite.auth.service;

import com.quickbite.auth.dto.AuthDtos.*;
import com.quickbite.auth.entity.*;
import com.quickbite.auth.repository.UserRepository;
import com.quickbite.auth.security.JwtService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    UserRepository repo;

    @Mock
    PasswordEncoder encoder;

    @Mock
    JwtService jwt;

    @InjectMocks
    AuthService service;

    @Test
    void registerSuccessfully() {

        RegisterRequest request =
                new RegisterRequest("Test User",
                        "test@example.com", "secret123", null);

        when(repo.existsByEmail("test@example.com")).thenReturn(false);
        when(encoder.encode("secret123")).thenReturn("encoded");

        when(repo.save(any(User.class))).thenAnswer(inv -> {
            User user = inv.getArgument(0);
            user.setId(1L);
            return user;
        });

        when(jwt.generate(1L, "test@example.com", "CUSTOMER"))
                .thenReturn("test-token");

        AuthResponse response = service.register(request);

        assertEquals("test-token", response.token());
        assertEquals(1L, response.userId());
        assertEquals("CUSTOMER", response.role());
    }

    @Test
    void registerRejectsDuplicateEmail() {

        when(repo.existsByEmail("test@example.com")).thenReturn(true);

        RegisterRequest request =
                new RegisterRequest("Test User",
                        "test@example.com", "secret123", null);

        assertThrows(IllegalArgumentException.class,
                () -> service.register(request));

        verify(repo, never()).save(any());
    }

    @Test
    void loginSuccessfully() {

        User user = new User(
                "test@example.com", "Test User",
                "encoded", Role.CUSTOMER);

        user.setId(1L);

        when(repo.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(encoder.matches("secret123", "encoded")).thenReturn(true);

        when(jwt.generate(1L, "test@example.com", "CUSTOMER"))
                .thenReturn("login-token");

        AuthResponse response = service.login(
                new LoginRequest("test@example.com", "secret123"));

        assertEquals("login-token", response.token());
    }

    @Test
    void loginRejectsWrongPassword() {

        User user = new User(
                "test@example.com", "Test User",
                "encoded", Role.CUSTOMER);

        when(repo.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(encoder.matches("wrong", "encoded")).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> service.login(
                        new LoginRequest("test@example.com", "wrong")));
    }
}