package com.typebot.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateABTestRequest {
    
    @NotNull
    private Long chatbotId;
    
    private String name;
    
    @NotNull
    private Integer blockOrder;
    
    @NotNull
    private Long pathABlockId;  // 50% go here
    
    @NotNull
    private Long pathBBlockId;  // 50% go here
    
    private Integer pathAWeight = 50;  // Percentage (0-100)
}