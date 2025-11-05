package com.typebot.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.typebot.model.Integration;

@Repository
public interface IntegrationRepository extends JpaRepository<Integration, Long> {
    List<Integration> findByChatbotId(Long chatbotId);
    List<Integration> findByIntegrationType(String integrationType);
}