package com.typebot.repository;

import com.typebot.model.Result;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ResultRepository extends JpaRepository<Result, Long> {
    List<Result> findByChatbotId(Long chatbotId);
    Optional<Result> findBySessionId(String sessionId);
    List<Result> findByStatus(String status);
}
