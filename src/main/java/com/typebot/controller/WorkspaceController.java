package com.typebot.controller;

import com.typebot.ApiResponse.ApiResponse;
import com.typebot.ApiResponse.ApiResponseTemplete;
import com.typebot.dto.*;
import com.typebot.service.WorkspaceService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/workspaces")
@CrossOrigin(origins = "*")
public class WorkspaceController {
    
    @Autowired
    private WorkspaceService workspaceService;
    
    @Autowired
    ApiResponseTemplete apires;
    
//    /**
//     * List all workspaces for authenticated user
//     * Equivalent to: GET /v1/workspaces
//     */
//    @GetMapping
//    @PreAuthorize("isAuthenticated()")
//    public ResponseEntity<ListWorkspacesResponse> listWorkspaces() {
//        log.info("Fetching workspaces for authenticated user");
//        return ResponseEntity.ok(workspaceService.listWorkspaces());
//    }
//    
//    /**
//     * Get workspace details
//     */
//    @GetMapping("/{workspaceId}")
//    @PreAuthorize("isAuthenticated()")
//    public ResponseEntity<WorkspaceDTO> getWorkspace(@PathVariable Long workspaceId) {
//        log.info("Fetching workspace details for ID: {}", workspaceId);
//        return ResponseEntity.ok(workspaceService.getWorkspace(workspaceId));
//    }
//    
//    /**
//     * Create new workspace
//     */
//    @PostMapping
//    @PreAuthorize("isAuthenticated()")
//    public ResponseEntity<WorkspaceDTO> createWorkspace(
//            @Valid @RequestBody CreateWorkspaceRequest request) {
//        log.info("Creating new workspace: {}", request.getName());
//        return ResponseEntity.status(201).body(workspaceService.createWorkspace(request));
//    }
//    
//    /**
//     * Update workspace
//     */
//    @PutMapping("/{workspaceId}")
//    @PreAuthorize("isAuthenticated()")
//    public ResponseEntity<WorkspaceDTO> updateWorkspace(
//            @PathVariable Long workspaceId,
//            @Valid @RequestBody UpdateWorkspaceRequest request) {
//        log.info("Updating workspace ID: {}", workspaceId);
//        return ResponseEntity.ok(workspaceService.updateWorkspace(workspaceId, request));
//    }
//    
//    /**
//     * Delete workspace
//     */
//    @DeleteMapping("/{workspaceId}")
//    @PreAuthorize("isAuthenticated()")
//    public ResponseEntity<Void> deleteWorkspace(@PathVariable Long workspaceId) {
//        log.info("Deleting workspace ID: {}", workspaceId);
//        workspaceService.deleteWorkspace(workspaceId);
//        return ResponseEntity.noContent().build();
//    }
//    
//    /**
//     * Invite member to workspace
//     */
//    @PostMapping("/{workspaceId}/members")
//    @PreAuthorize("isAuthenticated()")
//    public ResponseEntity<WorkspaceMemberDTO> inviteMember(
//            @PathVariable Long workspaceId,
//            @Valid @RequestBody InviteMemberRequest request) {
//        log.info("Inviting member to workspace ID: {}", workspaceId);
//        return ResponseEntity.ok(workspaceService.inviteMember(workspaceId, request));
//    }
//    
//    /**
//     * Remove member from workspace
//     */
//    @DeleteMapping("/{workspaceId}/members/{memberId}")
//    @PreAuthorize("isAuthenticated()")
//    public ResponseEntity<Void> removeMember(
//            @PathVariable Long workspaceId,
//            @PathVariable Long memberId) {
//        log.info("Removing member {} from workspace {}", memberId, workspaceId);
//        workspaceService.removeMember(workspaceId, memberId);
//        return ResponseEntity.noContent().build();
//    }
//    
//    /**
//     * List all members of a workspace
//     */
//    @GetMapping("/{workspaceId}/members")
//    @PreAuthorize("isAuthenticated()")
//    public ResponseEntity<List<WorkspaceMemberDTO>> listMembers(
//            @PathVariable Long workspaceId) {
//        log.info("Listing members for workspace ID: {}", workspaceId);
//        return ResponseEntity.ok(workspaceService.listMembers(workspaceId));
//    }
    
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> listWorkspaces() {
        try {
            log.info("Fetching workspaces for authenticated user");
            ListWorkspacesResponse response = workspaceService.listWorkspaces();
            return apires.apires(response, 200, true);
        } catch (Exception e) {
            log.error("Error fetching workspaces", e);
            return apires.apiresponse(null, 400, false, e.getMessage());
        }
    }

    /** Get workspace details */
    @GetMapping("/{workspaceId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> getWorkspace(@PathVariable Long workspaceId) {
        try {
            log.info("Fetching workspace details for ID: {}", workspaceId);
            WorkspaceDTO workspace = workspaceService.getWorkspace(workspaceId);
            return apires.apires(workspace, 200, true);
        } catch (Exception e) {
            log.error("Error fetching workspace", e);
            return apires.apiresponse(null, 404, false, e.getMessage());
        }
    }

    /** Create new workspace */
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> createWorkspace(@Valid @RequestBody CreateWorkspaceRequest request) {
        try {
            log.info("Creating new workspace: {}", request.getName());
            WorkspaceDTO workspace = workspaceService.createWorkspace(request);
            return apires.apires(workspace, 201, true);
        } catch (Exception e) {
            log.error("Error creating workspace", e);
            return apires.apiresponse(null, 400, false, e.getMessage());
        }
    }

    /** Update workspace */
    @PutMapping("/{workspaceId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> updateWorkspace(
            @PathVariable Long workspaceId,
            @Valid @RequestBody UpdateWorkspaceRequest request) {
        try {
            log.info("Updating workspace ID: {}", workspaceId);
            WorkspaceDTO workspace = workspaceService.updateWorkspace(workspaceId, request);
            return apires.apires(workspace, 200, true);
        } catch (Exception e) {
            log.error("Error updating workspace", e);
            return apires.apiresponse(null, 400, false, e.getMessage());
        }
    }

    /** Delete workspace */
    @DeleteMapping("/{workspaceId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> deleteWorkspace(@PathVariable Long workspaceId) {
        try {
            log.info("Deleting workspace ID: {}", workspaceId);
            workspaceService.deleteWorkspace(workspaceId);
            return apires.apires(null, 204, true);
        } catch (Exception e) {
            log.error("Error deleting workspace", e);
            return apires.apiresponse(null, 400, false, e.getMessage());
        }
    }

    /** Invite member to workspace */
    @PostMapping("/{workspaceId}/members")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> inviteMember(
            @PathVariable Long workspaceId,
            @Valid @RequestBody InviteMemberRequest request) {
        try {
            log.info("Inviting member to workspace ID: {}", workspaceId);
            WorkspaceMemberDTO member = workspaceService.inviteMember(workspaceId, request);
            return apires.apires(member, 200, true);
        } catch (Exception e) {
            log.error("Error inviting member", e);
            return apires.apiresponse(null, 400, false, e.getMessage());
        }
    }

    /** Remove member from workspace */
    @DeleteMapping("/{workspaceId}/members/{memberId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> removeMember(
            @PathVariable Long workspaceId,
            @PathVariable Long memberId) {
        try {
            log.info("Removing member {} from workspace {}", memberId, workspaceId);
            workspaceService.removeMember(workspaceId, memberId);
            return apires.apires(null, 204, true);
        } catch (Exception e) {
            log.error("Error removing member", e);
            return apires.apiresponse(null, 400, false, e.getMessage());
        }
    }

    /** List all members of a workspace */
    @GetMapping("/{workspaceId}/members")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> listMembers(@PathVariable Long workspaceId) {
        try {
            log.info("Listing members for workspace ID: {}", workspaceId);
            List<WorkspaceMemberDTO> members = workspaceService.listMembers(workspaceId);
            return apires.apires(members, 200, true);
        } catch (Exception e) {
            log.error("Error listing members", e);
            return apires.apiresponse(null, 400, false, e.getMessage());
        }
    }
}
