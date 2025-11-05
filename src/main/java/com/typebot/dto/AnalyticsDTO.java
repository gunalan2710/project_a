package com.typebot.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AnalyticsDTO {
    private Long totalSessions;
    private Long completedSessions;
    private Double completionRate;
    private Double averageSessionDuration;
    
    
}