package com.typebot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateConditionRequest {
    
    @NotNull
    private Long chatbotId;
    
    @NotBlank
    private String name;
    
    @NotNull
    private Integer blockOrder;
    
    @NotBlank
    private String condition;  // e.g., "{{userType}} === 'premium'"
    
    @NotNull
    private Long trueBlockId;  // Go here if condition is true
    
    @NotNull
    private Long falseBlockId; // Go here if condition is false
}