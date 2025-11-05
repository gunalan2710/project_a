package com.typebot.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.typebot.ApiResponse.ApiResponse;
import com.typebot.ApiResponse.ApiResponseTemplete;
import com.typebot.dto.ResultDTO;
import com.typebot.dto.SaveAnswerRequest;
import com.typebot.dto.StartSessionRequest;
import com.typebot.service.ResultService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/v1/results")
@CrossOrigin(origins = "*")
public class ResultController {
	
    @Autowired
    private ResultService resultService;
    @Autowired
    ApiResponseTemplete apires;

//    /**
//     * Start new chat session
//     */
//    @PostMapping("/session")
//    public ResponseEntity<ResultDTO> startSession(@RequestBody StartSessionRequest request) {
//        log.info("Starting new session for chatbot ID: {}", request.getChatbotId());
//        return ResponseEntity.ok(resultService.startSession(request.getChatbotId()));
//    }
//
//    /**
//     * Save answer to session
//     */
//    @PostMapping("/{sessionId}/answer")
//    public ResponseEntity<ResultDTO> saveAnswer(
//            @PathVariable String sessionId,
//            @Valid @RequestBody SaveAnswerRequest request) {
//        log.info("Saving answer for session: {}", sessionId);
//        return ResponseEntity.ok(resultService.saveAnswer(sessionId, request));
//    }
//
//    /**
//     * Complete session
//     */
//    @PostMapping("/{sessionId}/complete")
//    public ResponseEntity<ResultDTO> completeSession(@PathVariable String sessionId) {
//        log.info("Completing session: {}", sessionId);
//        return ResponseEntity.ok(resultService.completeSession(sessionId));
//    }
//
//    /**
//     * Export results to CSV
//     */
//    @GetMapping("/{chatbotId}/export")
//    @PreAuthorize("isAuthenticated()")
//    public ResponseEntity<String> exportResults(@PathVariable Long chatbotId) {
//        log.info("Exporting results for chatbot ID: {}", chatbotId);
//        return ResponseEntity.ok(resultService.exportToCSV(chatbotId));
//    }
    
    @PostMapping("/session")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> startSession(@RequestBody StartSessionRequest request) {
        try {
            log.info("Starting new session for chatbot ID: {}", request.getChatbotId());
            ResultDTO result = resultService.startSession(request.getChatbotId());
            return apires.apires(result, 200, true);
        } catch (Exception e) {
            log.error("Error starting session", e);
            return apires.apiresponse(null, 400, false, e.getMessage());
        }
    }

    /** Save answer to session */
    @PostMapping("/{sessionId}/answer")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> saveAnswer(
            @PathVariable String sessionId,
            @Valid @RequestBody SaveAnswerRequest request) {
        try {
            log.info("Saving answer for session: {}", sessionId);
            ResultDTO result = resultService.saveAnswer(sessionId, request);
            return apires.apires(result, 200, true);
        } catch (Exception e) {
            log.error("Error saving answer", e);
            return apires.apiresponse(null, 400, false, e.getMessage());
        }
    }

    /** Complete session */
    @PostMapping("/{sessionId}/complete")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> completeSession(@PathVariable String sessionId) {
        try {
            log.info("Completing session: {}", sessionId);
            ResultDTO result = resultService.completeSession(sessionId);
            return apires.apires(result, 200, true);
        } catch (Exception e) {
            log.error("Error completing session", e);
            return apires.apiresponse(null, 400, false, e.getMessage());
        }
    }

    /** Export results to CSV */
    @GetMapping("/{chatbotId}/export")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> exportResults(@PathVariable Long chatbotId) {
        try {
            log.info("Exporting results for chatbot ID: {}", chatbotId);
            String csvData = resultService.exportToCSV(chatbotId);
            return apires.apires(csvData, 200, true);
        } catch (Exception e) {
            log.error("Error exporting results", e);
            return apires.apiresponse(null, 400, false, e.getMessage());
        }
    }
}
