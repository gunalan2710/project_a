package com.typebot.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class IntegrationDTO {
    private Long id;
    private String integrationType;
    private Boolean isActive;
    

    
    
    
}