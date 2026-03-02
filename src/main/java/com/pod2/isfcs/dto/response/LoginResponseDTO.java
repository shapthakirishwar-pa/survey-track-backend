package com.pod2.isfcs.dto.response;

public record LoginResponseDTO(
        String accessToken,
        String email,
        String role
) {
}
