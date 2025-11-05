package com.typebot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateScriptRequest {
    
    @NotNull
    private Long chatbotId;
    
    @NotBlank
    private String name;
    
    @NotNull
    private Integer blockOrder;
    
    @NotBlank
    private String script;  // JavaScript code
    
    private Long nextBlockId;
}