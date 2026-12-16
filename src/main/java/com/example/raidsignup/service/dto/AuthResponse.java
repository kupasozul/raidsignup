package com.example.raidsignup.service.dto;

import java.util.Set;

public record AuthResponse(
        String token,
        String username,
        Set<String> roles
) {
}