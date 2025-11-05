package com.typebot.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

import com.typebot.Enum.WorkspacePlan;

@Data
@Builder
public class WorkspaceDTO {
    private Long id;
    private String name;
    private String icon;
    private WorkspacePlan plan;
    private Integer memberCount;
    private Integer chatbotCount;
    private LocalDateTime createdAt;
}