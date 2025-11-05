package com.typebot.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ExecuteBlockRequest {
    @NotNull
    private Long blockId;
    private String userInput;
    private String sessionId;
    

    
    
    
}