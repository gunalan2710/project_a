package com.typebot.controller;

import com.typebot.ApiResponse.ApiResponse;
import com.typebot.ApiResponse.ApiResponseTemplete;
import com.typebot.dto.*;
import com.typebot.service.LogicService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/logic")
@CrossOrigin(origins = "*")
public class LogicController {
    
    @Autowired
    private LogicService logicService;
    
    @Autowired
    ApiResponseTemplete apires;
    
    /**
     * Get all logic blocks for a chatbot
     */
    @GetMapping("/chatbot/{chatbotId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> getLogicBlocks(@PathVariable Long chatbotId) {
    	try {
    	    log.info("Fetching logic blocks for chatbot ID: {}", chatbotId);
    	    List<BlockDTO> blockDTOs=logicService.getLogicBlocksByChatbot(chatbotId);
    	    return apires.apires(blockDTOs, 200, true);
		} catch (Exception e) {
			return apires.apiresponse(null, 404, false,e.getMessage());
		}
    
    }
    
    /**
     * Get specific logic block
     */
    @GetMapping("/{logicId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> getLogicBlock(@PathVariable Long logicId) {
    	try {
    		 log.info("Fetching logic block ID: {}", logicId);
    		 BlockDTO logicBlockDTO=logicService.getLogicBlock(logicId);
    	        return apires.apires( logicBlockDTO, 200, true);
		} catch (Exception e) {
			return apires.apiresponse(null, 404, false,e.getMessage());
		}
       
    }
    
    /**
     * Create conditional logic
     */
    @PostMapping("/condition")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> createCondition(@Valid @RequestBody CreateConditionRequest request) {
        try {
        	BlockDTO logicBlockDTO = logicService.createCondition(request);
            return apires.apires(logicBlockDTO, 201, true);
        } catch (Exception e) {
            return apires.apiresponse(null, 400, false, e.getMessage());
        }
    }
    
    /**
     * Create set variable logic
     */
    
    @PostMapping("/variable")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> createSetVariable(@Valid @RequestBody CreateSetVariableRequest request) {
        try {
        	  log.info("Creating set variable logic for chatbot: {}", request.getChatbotId());
        	  BlockDTO logicBlockDTO = logicService.createSetVariable(request);
            return apires.apires(logicBlockDTO, 201, true);
        } catch (Exception e) {
            return apires.apiresponse(null, 400, false, e.getMessage());
        }
    }
    
    /**
     * Create script logic
     */
    
    
    @PostMapping("/script")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> createScript(@Valid @RequestBody CreateScriptRequest request) {
        try {
        	 log.info("Creating script logic for chatbot: {}", request.getChatbotId());
        	 BlockDTO logicBlockDTO = logicService.createScript(request);
            return apires.apires(logicBlockDTO, 201, true);
        } catch (Exception e) {
            return apires.apiresponse(null, 400, false, e.getMessage());
        }
    }
    
    /**
     * Create redirect logic
     */
 
    
    
    @PostMapping("/redirect")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> createRedirect(@Valid @RequestBody CreateRedirectRequest request) {
        try {
        	 log.info("Creating redirect logic for chatbot: {}", request.getChatbotId());
        	 BlockDTO logicBlockDTO = logicService.createRedirect(request);
            return apires.apires(logicBlockDTO, 201, true);
        } catch (Exception e) {
            return apires.apiresponse(null, 400, false, e.getMessage());
        }
    }
    
    /**
     * Create A/B test logic
     */
    
    @PostMapping("/ab-test")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> createABTest(@Valid @RequestBody CreateABTestRequest request) {
        try {
        	   log.info("Creating A/B test logic for chatbot: {}", request.getChatbotId());
        	   BlockDTO logicBlockDTO = logicService.createABTest(request);
            return apires.apires(logicBlockDTO, 201, true);
        } catch (Exception e) {
            return apires.apiresponse(null, 400, false, e.getMessage());
        }
    }
    /**
     * Update logic block
     */
    
//    @PutMapping("/{logicId}")
//    @PreAuthorize("isAuthenticated()")
//    public ResponseEntity<ApiResponse> updateLogic(@PathVariable Long logicId, @Valid @RequestBody UpdateLogicRequest request) {
//        try {
//        	  log.info("Updating logic block ID: {}", logicId);
//            LogicBlockDTO updatedBlock = logicService.updateLogic(logicId, request);
//            return apires.apires(updatedBlock, 200, true);
//        } catch (Exception e) {
//            return apires.apiresponse(null, 400, false, e.getMessage());
//        }
//    }
    
    /**
     * Delete logic block
     */
    
    @DeleteMapping("/{logicId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> deleteLogic(@PathVariable Long logicId) {
        try {
        	  log.info("Deleting logic block ID: {}", logicId);
            logicService.deleteLogic(logicId);
            return apires.apires(null, 204, true);
        } catch (Exception e) {
            return apires.apiresponse(null, 400, false, e.getMessage());
        }
    }
    /**
     * Test/Execute logic (for testing purposes)
     */
    
    @PostMapping("/{logicId}/test")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> testLogic(@PathVariable Long logicId, @RequestBody TestLogicRequest request) {
        try {
        	 log.info("Testing logic block ID: {}", logicId);
            TestLogicResponse response = logicService.testLogic(logicId, request);
            return apires.apires(response, 200, true);
        } catch (Exception e) {
            return apires.apiresponse(null, 400, false, e.getMessage());
        }
    }
    
    /**
     * Reorder logic blocks
     */
    
    @PostMapping("/reorder")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> reorderLogic(@RequestBody ReorderLogicRequest request) {
        try {
        	 log.info("Reordering logic blocks for chatbot: {}", request.getChatbotId());
            logicService.reorderLogic(request);
            return apires.apires(null, 200, true);
        } catch (Exception e) {
            return apires.apiresponse(null, 400, false, e.getMessage());
        }
    }
}