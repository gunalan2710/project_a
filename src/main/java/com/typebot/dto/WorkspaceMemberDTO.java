package com.typebot.dto;


import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

import com.typebot.Enum.WorkspaceRole;

@Data
@Builder
public class WorkspaceMemberDTO {
    private Long id;
    private Long userId;
    private String email;
    private String name;
    private WorkspaceRole role;
    private LocalDateTime joinedAt;
}