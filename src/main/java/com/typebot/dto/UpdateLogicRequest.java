package com.typebot.dto;

import lombok.Data;

@Data
public class UpdateLogicRequest {
    
    private String name;
    
    private String condition;  // For CONDITION and SCRIPT types
    
    private Long trueBlockId;  // Next block if condition is true / Path A
    
    private Long falseBlockId; // Next block if condition is false / Path B
    
    private String variableName;  // For SET_VARIABLE type
    
    private String variableValue; // For SET_VARIABLE type
    
    private Integer blockOrder;  // Change position in flow
    
    private String configuration; // JSON configuration for advanced settings
}