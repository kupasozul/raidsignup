package com.example.raidsignup.service;

import com.example.raidsignup.data.entity.Role;
import com.example.raidsignup.data.repository.UserRepository;
import com.example.raidsignup.security.JwtService;
import com.example.raidsignup.service.dto.AuthResponse;
import com.example.raidsignup.service.dto.LoginRequest;
import com.example.raidsignup.service.dto.RegisterRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class AuthServiceTests {
    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Test
    void registrationCreatesAUserWithAnEncodedPasswordAndJwt() {
        AuthResponse response = authService.register(
                new RegisterRequest("test-player", "player-password")
        );

        assertEquals("test-player", response.username());
        assertEquals(Set.of(Role.ROLE_USER.name()), response.roles());
        assertEquals("test-player", jwtService.parseClaims(response.token()).getSubject());

        String passwordHash = userRepository.findByUsername("test-player")
                .orElseThrow()
                .getPasswordHash();
        assertNotEquals("player-password", passwordHash);
        assertTrue(passwordEncoder.matches("player-password", passwordHash));
    }

    @Test
    void duplicateUsernameIsRejected() {
        RegisterRequest request = new RegisterRequest("same-player", "player-password");
        authService.register(request);

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> authService.register(request)
        );

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
    }

    @Test
    void loginAcceptsValidCredentialsAndRejectsAnInvalidPassword() {
        authService.register(new RegisterRequest("login-player", "player-password"));

        AuthResponse response = authService.login(
                new LoginRequest("login-player", "player-password")
        );

        assertEquals("login-player", response.username());
        assertTrue(response.roles().contains(Role.ROLE_USER.name()));
        assertFalse(response.token().isBlank());

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> authService.login(new LoginRequest("login-player", "wrong-password"))
        );

        assertEquals(HttpStatus.UNAUTHORIZED, error.getStatusCode());
    }
}
