package com.fittrack.api.dto;

public record TokenResponseDTO(String token, String type, String username) {
    public TokenResponseDTO(String token, String username) {
        this(token, "Bearer", username);
    }
}