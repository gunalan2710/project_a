package com.typebot.service;

import com.typebot.model.*;
import com.typebot.dto.*;
import com.typebot.repository.*;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;
	
@Slf4j
@Service
@Transactional
public class IntegrationService {

    @Autowired
    private IntegrationRepository integrationRepository;
    @Autowired
    private ChatbotRepository chatbotRepository;

    public List<IntegrationDTO> getIntegrationsByChatbot(Long chatbotId) {
        return integrationRepository.findByChatbotId(chatbotId).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    private IntegrationDTO convertToDTO(Integration integration) {
        return IntegrationDTO.builder()
            .id(integration.getId())
            .integrationType(integration.getIntegrationType())
            .isActive(integration.getIsActive())
            .build();
    }
    
    public IntegrationDTO createIntegration(CreateIntegrationRequest request) {
        Chatbot chatbot = chatbotRepository.findById(request.getChatbotId())
            .orElseThrow(() -> new RuntimeException("Chatbot not found"));

        Integration integration = Integration.builder()
            .chatbot(chatbot)
            .integrationType(request.getIntegrationType())
            .credentials(request.getCredentials())
            .isActive(true)
            .build();

        Integration saved = integrationRepository.save(integration);
        log.info("Created new integration: {}", saved.getIntegrationType());
        
        return convertToDTO(saved);
    }

    /**
     * Test integration
     */
    public TestIntegrationResponse testIntegration(Long integrationId) {
        Integration integration = integrationRepository.findById(integrationId)
            .orElseThrow(() -> new RuntimeException("Integration not found"));

        // Simplified test - in real app, test with actual API
        boolean success = true;
        String message = "Integration test successful";

        log.info("Tested integration: {}", integrationId);
        
        return new TestIntegrationResponse(success, message);
    }

    /**
     * Delete integration
     */
    public TestIntegrationResponse deleteIntegration(Long id) {
        Integration integration = integrationRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Integration not found"));
        
        integrationRepository.delete(integration);
        log.info("Deleted integration with ID: {}", id);
		return null;
    }

    
//    public ExecuteBlockResponse executeBlock(Long chatbotId, ExecuteBlockRequest request) {
//        // ... existing code ...
//        
//        // Check if next block is a logic block
//        LogicBlock logicBlock = logicBlockRepository.findById(nextBlockId).orElse(null);
//        
//        if (logicBlock != null) {
//            // Evaluate logic
//            Long resultBlockId = logicService.evaluateLogic(logicBlock, sessionVariables);
//            
//            // Get the actual content block to display
//            Block actualBlock = blockRepository.findById(resultBlockId).orElse(null);
//            
//            return convertToResponse(actualBlock);
//        }
//        
//        // ... rest of code ...
//    }

//	public Object createIntegration(@Valid CreateIntegrationRequest request) {
//		// TODO Auto-generated method stub
//		return null;
//	}
}
