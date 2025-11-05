package com.typebot.dto;


import com.typebot.Enum.WorkspaceRole;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class InviteMemberRequest {
    
    @NotBlank
    @Email
    private String email;
    
    private WorkspaceRole role = WorkspaceRole.MEMBER;
}