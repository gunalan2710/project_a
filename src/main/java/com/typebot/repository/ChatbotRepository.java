package com.typebot.repository;

import com.typebot.model.Chatbot;
import com.typebot.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ChatbotRepository extends JpaRepository<Chatbot, Long> {
    List<Chatbot> findByCreator(User creator);
    List<Chatbot> findByIsPublished(Boolean isPublished);
}
