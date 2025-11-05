package com.typebot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateSetVariableRequest {
    
    @NotNull
    private Long chatbotId;
    
    @NotBlank
    private String name;
    
    @NotNull
    private Integer blockOrder;
    
    @NotBlank
    private String variableName;  // e.g., "userName"
    
    @NotBlank
    private String variableValue; // e.g., "{{input}}" or static value
    
    private Long nextBlockId;
}