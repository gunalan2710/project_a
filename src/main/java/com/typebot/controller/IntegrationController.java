package com.typebot.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.typebot.ApiResponse.ApiResponse;
import com.typebot.ApiResponse.ApiResponseTemplete;
import com.typebot.dto.CreateIntegrationRequest;
import com.typebot.dto.IntegrationDTO;
import com.typebot.dto.TestIntegrationResponse;
import com.typebot.service.IntegrationService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/v1/integrations")
@CrossOrigin(origins = "*")
public class IntegrationController {


	
    @Autowired
    private IntegrationService integrationService;
    
    @Autowired
    ApiResponseTemplete apires;

    /**
     * Get all integrations for a chatbot
     */
    @GetMapping("/chatbot/{chatbotId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> getIntegrations(@PathVariable Long chatbotId) {
    	try {
    		log.info("Fetching integrations for chatbot ID: {}", chatbotId);
    		List<IntegrationDTO> integrationDTOs=integrationService.getIntegrationsByChatbot(chatbotId);
    		 return apires.apires(integrationDTOs, 200, true);
		} catch (Exception e) {
			return apires.apiresponse(null, 404, false,e.getMessage());
		}
        
    }

    /**
     * Add new integration
     */
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> addIntegration(@Valid @RequestBody CreateIntegrationRequest request) {
    	try {
    		 log.info("Adding integration: {}", request.getIntegrationType());
    		IntegrationDTO dto=integrationService.createIntegration(request);
    		return apires.apires(dto, 200, true);
		} catch (Exception e) {
			return apires.apiresponse(null, 404, false,e.getMessage());
		}
       
    }

    /**
     * Test integration
     */
    @PostMapping("/{id}/test")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> testIntegration(@PathVariable Long id) {
    	try {
    		log.info("Testing integration with ID: {}", id);
    		TestIntegrationResponse response=integrationService.testIntegration(id);
    		return apires.apires(response, 200, true);
		} catch (Exception e) {
			return apires.apiresponse(null, 404, false,e.getMessage());
		}
        
    }

    /**
     * Delete integration
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> deleteIntegration(@PathVariable Long id) {
    	try {
    		log.info("Deleting integration with ID: {}", id);
    		TestIntegrationResponse response=integrationService.deleteIntegration(id);
    		return apires.apires(response, 200, true);
		} catch (Exception e) {
			return apires.apiresponse(null, 404, false,e.getMessage());
		}
        
    }
}
