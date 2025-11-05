//package com.typebot.repository;
//
//import java.time.LocalDateTime;
//import java.util.List;
//import java.util.Optional;
//
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Modifying;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.stereotype.Repository;
//
//import com.typebot.model.ChatSession;
//
//import io.lettuce.core.dynamic.annotation.Param;
//
//@Repository
//public interface ChatSessionRepository extends JpaRepository<ChatSession, Long> {
//    Optional<ChatSession> findBySessionId(String sessionId);
//    
//    // Clean up old sessions (optional)
//    @Modifying
//    @Query("DELETE FROM ChatSession cs WHERE cs.lastAccessedAt < :cutoffTime")
//    void deleteOldSessions(@Param("cutoffTime") LocalDateTime cutoffTime);
//    
//    // Find active sessions for a chatbot
//    List<ChatSession> findByChatbotIdAndLastAccessedAtAfter(Long chatbotId, LocalDateTime cutoffTime);
//}