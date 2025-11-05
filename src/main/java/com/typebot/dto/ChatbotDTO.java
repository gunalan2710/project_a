package com.typebot.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChatbotDTO {
    private Long id;
    private String name;
    private String description;
    private Boolean isPublished;
    private String theme;
    private Long views;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    
    
}
