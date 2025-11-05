package com.typebot.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TokenVerificationResponse {
    
    private Boolean valid;
    private String email;
    private String message;
    private LocalDateTime expiresAt;
}