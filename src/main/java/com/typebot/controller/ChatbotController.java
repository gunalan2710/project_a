package com.typebot.controller;
import com.typebot.model.*;
import com.typebot.ApiResponse.ApiResponse;
import com.typebot.ApiResponse.ApiResponseTemplete;
import com.typebot.dto.*;
import com.typebot.service.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * ChatBot Controller - REST API endpoints for chatbot management
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/chatbots")
@CrossOrigin(origins = "*")
public class ChatbotController {
	

    @Autowired
    private ChatbotService chatbotService;

    @Autowired
    private BlockService blockService;

    @Autowired
    private ResultService resultService;
    
    @Autowired
    ApiResponseTemplete apires;
    
    
    


    /**
     * Get all chatbots for current user
     * @throws Exception 
     */
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> getAllChatbots() throws Exception {
    	try {
    		log.info("Fetching all chatbots");
    		List<ChatbotDTO> chatbotDTOs=chatbotService.getAllChatbots();
    		return apires.apires(chatbotDTOs, 200, true);
		} catch (Exception e) {
			return apires.apiresponse(null, 404, false,e.getMessage());
		}
    }

    /**
     * Get chatbot by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getChatbot(@PathVariable Long id) {
    	try {
    		  log.info("Fetching chatbot with ID: {}", id);
    		  ChatbotDTO dto=chatbotService.getChatbotById(id);
    	        return apires.apires(dto, 200, true);
		} catch (Exception e) {
			return apires.apiresponse(null, 404, false,e.getMessage());
		}
      
    }

    /**
     * Create new chatbot
     * @throws Exception 
     */
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> createChatbot(@RequestBody CreateChatbotRequest request) throws Exception {
    	try {
    		 log.info("Creating new chatbot: {}", request.getName());
    	        ChatbotDTO created = chatbotService.createChatbot(request);
    	        return apires.apires(created, 200, true);
		} catch (Exception e) {
			return apires.apiresponse(null, 404, false,e.getMessage());
		}
       
    }

    /**
     * Update chatbot
     */
    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> updateChatbot(
            @PathVariable Long id,
            @Valid @RequestBody UpdateChatbotRequest request) {
    	try {
    		log.info("Updating chatbot with ID: {}", id);
    		ChatbotDTO dto=chatbotService.updateChatbot(id, request);
    		return apires.apires(dto, 200, true);
		} catch (Exception e) {
			return apires.apiresponse(null, 404, false,e.getMessage());
		}
        
    }

    /**
     * Delete chatbot
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> deleteChatbot(@PathVariable Long id) {
    	try {
    		log.info("Deleting chatbot with ID: {}", id);
    		ChatbotDTO dto = chatbotService.deleteChatbot(id);
    		return apires.apires(dto, 200, true);
		} catch (Exception e) {
			return apires.apiresponse(null, 404, false,e.getMessage());
		}
        
    }

    /**
     * Publish chatbot
     */
    @PostMapping("/{id}/publish")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> publishChatbot(@PathVariable Long id) {
    	try {
    		 log.info("Publishing chatbot with ID: {}", id);
    		 ChatbotDTO dto=chatbotService.publishChatbot(id);
    		 return apires.apires(dto, 200, true);
		} catch (Exception e) {
			return apires.apiresponse(null, 404, false,e.getMessage());
		}
       
    }

    /**
     * Get chatbot results
     */
    @GetMapping("/{id}/results")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> getChatbotResults(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
    	try {
    		 log.info("Fetching results for chatbot ID: {}", id);
    		 List<ResultDTO> dtos= resultService.getResultsByChatbot(id, page, size);
    		 return apires.apires(dtos, 200, true);
		} catch (Exception e) {
			return apires.apiresponse(null, 404, false,e.getMessage());
		}
       
    }

    /**
     * Get chatbot analytics
     */
    @GetMapping("/{id}/analytics")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> getAnalytics(@PathVariable Long id) {
    	try {
    		log.info("Fetching analytics for chatbot ID: {}", id);
            AnalyticsDTO analyticsDTOs= chatbotService.getAnalytics(id);
            return apires.apires(analyticsDTOs, 200, true);
		} catch (Exception e) {
			return apires.apiresponse(null, 404, false,e.getMessage());
		}
        
    }
}