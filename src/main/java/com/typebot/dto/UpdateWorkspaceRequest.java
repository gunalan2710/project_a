package com.typebot.dto;


import com.typebot.Enum.WorkspacePlan;

import lombok.Data;

@Data
public class UpdateWorkspaceRequest {
    private String name;
    private String icon;
    private WorkspacePlan plan;
}