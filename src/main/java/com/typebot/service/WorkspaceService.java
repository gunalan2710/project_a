package com.typebot.service;

import com.typebot.Enum.WorkspacePlan;
import com.typebot.Enum.WorkspaceRole;
import com.typebot.dto.*;
import com.typebot.model.*;
import com.typebot.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class WorkspaceService {
    
    @Autowired
    private WorkspaceRepository workspaceRepository;
    
    @Autowired
    private WorkspaceMemberRepository workspaceMemberRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * List all workspaces for authenticated user
     */
    public ListWorkspacesResponse listWorkspaces() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email);
        
        if (user == null) {
            throw new RuntimeException("User not found");
        }
        
        // Find all workspaces where user is a member
        List<WorkspaceMember> memberships = workspaceMemberRepository
                .findByUserId(user.getId());
        
        List<WorkspaceDTO> workspaces = memberships.stream()
                .map(member -> convertToDTO(member.getWorkspace()))
                .collect(Collectors.toList());
        
        return ListWorkspacesResponse.builder()
                .workspaces(workspaces)
                .build();
    }
    
    /**
     * Get workspace details
     * @throws Exception 
     */
    public WorkspaceDTO getWorkspace(Long workspaceId) throws Exception {
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new Exception("Workspace not found"));
        
        // Verify user has access
        verifyUserAccess(workspace);
        
        return convertToDTO(workspace);
    }
    
    /**
     * Create new workspace
     */
    @Transactional
    public WorkspaceDTO createWorkspace(CreateWorkspaceRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email);
        
        if (user == null) {
            throw new RuntimeException("User not found");
        }
        
        // Create workspace
        Workspace workspace = Workspace.builder()
                .name(request.getName())
                .icon(request.getIcon())
                .plan(WorkspacePlan.FREE)
                .build();
        
        Workspace saved = workspaceRepository.save(workspace);
        
        // Add creator as owner
        WorkspaceMember member = WorkspaceMember.builder()
                .workspace(saved)
                .user(user)
                .role(WorkspaceRole.OWNER)
                .build();
        
        workspaceMemberRepository.save(member);
        
        log.info("Created workspace {} for user {}", saved.getId(), email);
        
        return convertToDTO(saved);
    }
    
    /**
     * Update workspace
     * @throws Exception 
     */
    @Transactional
    public WorkspaceDTO updateWorkspace(Long workspaceId, UpdateWorkspaceRequest request) throws Exception {
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new  Exception("Workspace not found"));
        
        // Verify user is owner or admin
        verifyUserRole(workspace, WorkspaceRole.ADMIN);
        
        if (request.getName() != null) {
            workspace.setName(request.getName());
        }
        if (request.getIcon() != null) {
            workspace.setIcon(request.getIcon());
        }
        if (request.getPlan() != null) {
            workspace.setPlan(request.getPlan());
        }
        
        Workspace updated = workspaceRepository.save(workspace);
        
        return convertToDTO(updated);
    }
    
    /**
     * Delete workspace
     * @throws Exception 
     */
    @Transactional
    public void deleteWorkspace(Long workspaceId) throws Exception {
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new RuntimeException("Workspace not found"));
        
        // Only owner can delete
        verifyUserRole(workspace, WorkspaceRole.OWNER);
        
        workspaceRepository.delete(workspace);
        log.info("Deleted workspace {}", workspaceId);
    }
    
    /**
     * Invite member to workspace
     * @throws Exception 
     */
    @Transactional
    public WorkspaceMemberDTO inviteMember(Long workspaceId, InviteMemberRequest request) throws Exception {
    	 Workspace workspace = workspaceRepository.findById(workspaceId)
    			 .orElseThrow(()-> new Exception(workspaceId+"Workspace not found"));
    			
        
        // Verify user can invite
        verifyUserRole(workspace, WorkspaceRole.ADMIN);
        
        User invitedUser = userRepository.findByEmail(request.getEmail());
        if (invitedUser == null) {
            throw new RuntimeException("User not found");
        }
        
        // Check if already a member
        boolean alreadyMember = workspaceMemberRepository
                .existsByWorkspaceIdAndUserId(workspaceId, invitedUser.getId());
        
        if (alreadyMember) {
            throw new RuntimeException("User is already a member");
        }
        
        WorkspaceMember member = WorkspaceMember.builder()
                .workspace(workspace)
                .user(invitedUser)
                .role(request.getRole())
                .build();
        
        WorkspaceMember saved = workspaceMemberRepository.save(member);
        
        return convertToMemberDTO(saved);
    }
    
    /**
     * Remove member from workspace
     * @throws Exception 
     */
    @Transactional
    public void removeMember(Long workspaceId, Long memberId) throws Exception {
        // Verify user can remove members
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new RuntimeException("Workspace not found"));
        
        verifyUserRole(workspace, WorkspaceRole.ADMIN);
        
        workspaceMemberRepository.deleteById(memberId);
    }
    
    /**
     * List members
     * @throws Exception 
     */
    public List<WorkspaceMemberDTO> listMembers(Long workspaceId) throws Exception {
    	try {
    		Workspace workspace = workspaceRepository.findById(workspaceId)
                    .orElseThrow(() -> new RuntimeException("Workspace not found"));
            
            verifyUserAccess(workspace);
            
            return workspaceMemberRepository.findByWorkspaceId(workspaceId).stream()
                    .map(this::convertToMemberDTO)
                    .collect(Collectors.toList());
		} catch (Exception e) {
			throw new Exception(e.getMessage());
		}
        
    }
    
    // Helper methods
    
    private void verifyUserAccess(Workspace workspace) throws Exception {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email);
        
        boolean isMember = workspaceMemberRepository
                .existsByWorkspaceIdAndUserId(workspace.getId(), user.getId());
        
        if (!isMember) {
            throw new Exception("Access denied");
        }
    }
    
    private void verifyUserRole(Workspace workspace, WorkspaceRole requiredRole) throws Exception {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email);
        
        WorkspaceMember member = workspaceMemberRepository
                .findByWorkspaceIdAndUserId(workspace.getId(), user.getId())
                .orElseThrow(() -> new Exception(requiredRole+"Access denied"));
        
        if (requiredRole == WorkspaceRole.OWNER && member.getRole() != WorkspaceRole.OWNER) {
            throw new Exception("Only workspace owner can perform this action");
        }
        
        if (requiredRole == WorkspaceRole.ADMIN && 
            member.getRole() != WorkspaceRole.OWNER && 
            member.getRole() != WorkspaceRole.ADMIN) {
            throw new Exception("Admin access required");
        }
    }
    
    private WorkspaceDTO convertToDTO(Workspace workspace) {
        return WorkspaceDTO.builder()
                .id(workspace.getId())
                .name(workspace.getName())
                .icon(workspace.getIcon())
                .plan(workspace.getPlan())
                .memberCount(workspace.getMembers().size())
                .chatbotCount(workspace.getChatbots().size())
                .createdAt(workspace.getCreatedAt())
                .build();
    }
    
    private WorkspaceMemberDTO convertToMemberDTO(WorkspaceMember member) {
        return WorkspaceMemberDTO.builder()
                .id(member.getId())
                .userId(member.getUser().getId())
                .email(member.getUser().getEmail())
                .name(member.getUser().getName())
                .role(member.getRole())
                .joinedAt(member.getJoinedAt())
                .build();
    }
}