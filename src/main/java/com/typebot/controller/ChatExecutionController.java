//package com.typebot.controller;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.PathVariable;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import com.typebot.dto.ChatExecutionRequest;
//import com.typebot.dto.ChatExecutionResponse;
//import com.typebot.service.ChatExecutionService;
//
//import lombok.extern.slf4j.Slf4j;
//
//@RestController
//@RequestMapping("/api/v1/public/chat")
//@Slf4j
//public class ChatExecutionController {
//
//    @Autowired
//    private ChatExecutionService chatExecutionService;
//
//    @PostMapping("/{chatbotId}/execute")
//    public ResponseEntity<ChatExecutionResponse> executeChat(
//            @PathVariable Long chatbotId,
//            @RequestBody ChatExecutionRequest request) {
//        
//        log.info("Executing chat for chatbot: {}, session: {}, input: {}", 
//                chatbotId, request.getSessionId(), request.getUserInput());
//        
//        ChatExecutionResponse response = chatExecutionService.executeChat(chatbotId, request);
//        
//        return ResponseEntity.ok(response);
//    }
//}