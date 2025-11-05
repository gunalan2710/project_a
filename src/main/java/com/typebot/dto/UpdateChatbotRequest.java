package com.typebot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateChatbotRequest {
    private String name;
    private String description;
    private String theme;
    

    
    
}