package com.pod2.isfcs.dto.response;

public record AuthData(
        String accessToken,
        String refreshToken,
        String email,
        String role
) {}
