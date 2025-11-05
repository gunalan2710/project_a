package com.typebot.Enum;

public enum WorkspaceRole {
    OWNER,    // Can delete workspace, manage billing
    ADMIN,    // Can invite/remove members, manage all chatbots
    MEMBER,   // Can create and edit own chatbots
    VIEWER ,   // Read-only access
}