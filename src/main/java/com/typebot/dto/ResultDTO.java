package com.typebot.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ResultDTO {
    private String sessionId;
    private String status;
    private Double completionRate;
    private LocalDateTime createdAt;
    private Long chatbotId;
    private String chatbotName;
    private String answers;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    
	
    
}