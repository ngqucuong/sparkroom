package com.sparkroom.auth;

public record AuthResponse(
        String token,
        UserResponse user
) {}