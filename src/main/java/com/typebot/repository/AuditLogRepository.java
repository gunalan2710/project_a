package com.typebot.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.typebot.model.AuditLog;


public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    List<AuditLog> findByUserId(Long userId);
    List<AuditLog> findByEntityType(String entityType);
}