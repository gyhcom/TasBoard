package com.example.taskboard.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 인증 응답 DTO
 */
@Data
@AllArgsConstructor
public class AuthResponse {
    private String accessToken;
    private String email;
    private Long userId;
}