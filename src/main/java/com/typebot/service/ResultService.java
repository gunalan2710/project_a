package com.typebot.service;

import com.typebot.model.*;
import com.typebot.dto.*;
import com.typebot.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
public class ResultService {

    @Autowired
    private ResultRepository resultRepository;
    @Autowired
    private ChatbotRepository chatbotRepository;

    public ResultDTO startSession(Long chatbotId) {
        Chatbot chatbot = chatbotRepository.findById(chatbotId)
            .orElseThrow(() -> new RuntimeException("Chatbot not found"));

        Result result = Result.builder()
            .chatbot(chatbot)
            .sessionId(UUID.randomUUID().toString())
            .answers("{}")
            .completionRate(0.0)
            .status("ACTIVE")
            .startedAt(java.time.LocalDateTime.now())
            .build();

        Result saved = resultRepository.save(result);
        log.info("Started new session: {}", saved.getSessionId());
        
        return convertToDTO(saved);
    }

    /**
     * Save answer to session
     */
    public ResultDTO saveAnswer(String sessionId, SaveAnswerRequest request) {
        Result result = resultRepository.findBySessionId(sessionId)
            .orElseThrow(() -> new RuntimeException("Session not found"));

        // Update answers (simplified - in real app, parse JSON)
        result.setAnswers(request.getAnswer());
        
        Result updated = resultRepository.save(result);
        log.info("Saved answer for session: {}", sessionId);
        
        return convertToDTO(updated);
    }

    /**
     * Complete session
     */
    public ResultDTO completeSession(String sessionId) {
        Result result = resultRepository.findBySessionId(sessionId)
            .orElseThrow(() -> new RuntimeException("Session not found"));

        result.setStatus("COMPLETED");
        result.setCompletedAt(java.time.LocalDateTime.now());
        result.setCompletionRate(100.0);

        Result updated = resultRepository.save(result);
        log.info("Completed session: {}", sessionId);
        
        return convertToDTO(updated);
    }

    /**
     * Get results for a chatbot
     */
    public List<ResultDTO> getResultsByChatbot(Long chatbotId, int page, int size) {
        return resultRepository.findByChatbotId(chatbotId).stream()
            .skip(page * size)
            .limit(size)
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    /**
     * Export results to CSV
     */
    public String exportToCSV(Long chatbotId) {
        List<Result> results = resultRepository.findByChatbotId(chatbotId);
        
        StringBuilder csv = new StringBuilder("SessionId,Status,CompletionRate,CreatedAt\n");
        results.forEach(r -> csv.append(r.getSessionId())
            .append("\n")
            .append(r.getStatus())
            .append("\n")
            .append(r.getCompletionRate())
            .append("\n")
            .append(r.getCreatedAt())
            .append("\n")
            .append(r.getAnswers())
            .append("\n"));
        
        return csv.toString();
    }

    /**
     * Convert Result to DTO
     */
//    private ResultDTO convertToDTO(Result result) {
//        return ResultDTO.builder()
//            .sessionId(result.getSessionId())
//            .status(result.getStatus())
//            .completionRate(result.getCompletionRate())
//            .createdAt(result.getCreatedAt())
//            .build();
//    }
    
    
    private ResultDTO convertToDTO(Result result) {
        return ResultDTO.builder()
            .sessionId(result.getSessionId())
            .chatbotId(result.getChatbot() != null ? result.getChatbot().getId() : null)
            .chatbotName(result.getChatbot() != null ? result.getChatbot().getName() : null)
            .answers(result.getAnswers())
            .completionRate(result.getCompletionRate())
            .status(result.getStatus())
            .startedAt(result.getStartedAt())
            .completedAt(result.getCompletedAt())
            .createdAt(result.getCreatedAt())
            .build();
    }

}
