package com.typebot.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateRedirectRequest {
    
    @NotNull(message = "Chatbot ID is required")
    private Long chatbotId;
    
    private String name;  // Optional: e.g., "Skip to checkout"
    
    @NotNull(message = "Block order is required")
    private Integer blockOrder;
    
    @NotNull(message = "Target block ID is required")
    private Long targetBlockId;  // Block to jump to
}