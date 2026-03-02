package com.pod2.isfcs.dto.response;


public record RegisterResponseDTO(
        String email,
        String role,
        String department
) {}