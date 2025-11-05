package com.typebot.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.typebot.ApiResponse.ApiResponse;
import com.typebot.ApiResponse.ApiResponseTemplete;
import com.typebot.dto.ChatbotPublicDTO;
import com.typebot.dto.ExecuteBlockRequest;
import com.typebot.dto.ExecuteBlockResponse;
import com.typebot.repository.BlockRepository;
import com.typebot.repository.ChatbotRepository;
import com.typebot.service.ChatbotService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/v1/public/chat")
@CrossOrigin(origins = "*")
public class PublicChatController {

	
    @Autowired
    private ChatbotService chatbotService;
    
    @Autowired
    ApiResponseTemplete apires;
    
    
    @Autowired
    private BlockRepository blockRepository;
    
	
    @Autowired
    private ChatbotRepository chatbotRepository;

    /**
     * Get public chatbot details
     */
    @GetMapping("/{chatbotId}")
    public ResponseEntity<ApiResponse> getPublicChatbot(@PathVariable Long chatbotId) {
    	try {
    		log.info("Fetching public chatbot details for ID: {}", chatbotId);
    		ChatbotPublicDTO chatbotPublicDTO=chatbotService.getPublicChatbotDetails(chatbotId);
    		return apires.apires(chatbotPublicDTO, 200, true);
		} catch (Exception e) {
			return apires.apiresponse(null, 404, false,e.getMessage());
		}
        
    }

    /**
     * Execute chatbot (get next block based on user input)
     */
    @PostMapping("/{chatbotId}/execute")
    public ResponseEntity<ApiResponse> executeBlock(
            @PathVariable Long chatbotId,
            @RequestBody ExecuteBlockRequest request) {
    	try {
    		 log.info("Executing block for chatbot ID: {}", chatbotId);
    		 ExecuteBlockResponse blockResponse=chatbotService.executeBlock(chatbotId, request);
    		 return apires.apires(blockResponse, 200, true);
		} catch (Exception e) {
			return apires.apiresponse(null, 404, false,e.getMessage());
		}
       
    }
}