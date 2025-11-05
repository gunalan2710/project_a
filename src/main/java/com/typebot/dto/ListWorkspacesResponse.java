package com.typebot.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class ListWorkspacesResponse {
    private List<WorkspaceDTO> workspaces;
}