package com.typebot.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class ReorderLogicRequest {
    
    @NotNull(message = "Chatbot ID is required")
    private Long chatbotId;
    
    @NotEmpty(message = "Logic IDs list cannot be empty")
    private List<Long> logicIds;  // New order of logic block IDs
}