//package com.typebot.service;
//
//import java.time.LocalDateTime;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.HashMap;
//import java.util.LinkedHashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.UUID;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import com.fasterxml.jackson.core.type.TypeReference;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.typebot.dto.ChatExecutionRequest;
//import com.typebot.dto.ChatExecutionResponse;
//import com.typebot.dto.ChatMessage;
//import com.typebot.model.Block;
//import com.typebot.model.ChatSession;
//import com.typebot.repository.BlockRepository;
//import com.typebot.repository.ChatSessionRepository;
//
//import lombok.extern.slf4j.Slf4j;
//
//@Service
//@Slf4j
//public class ChatExecutionService {
//	@Autowired
//    private BlockRepository blockRepository;
//    
//    @Autowired
//    private ChatSessionRepository sessionRepository;
//    
//    @Autowired
//    private ObjectMapper objectMapper;
//
//    /**
//     * Execute chat based on session
//     */
//    public ChatExecutionResponse executeChat(Long chatbotId, ChatExecutionRequest request) {
//        // Get or create session
//        ChatSession session = getOrCreateSession(chatbotId, request.getSessionId());
//        
//        // Handle user input if provided
//        if (request.getUserInput() != null && !request.getUserInput().trim().isEmpty()) {
//            handleUserInput(session, request.getUserInput());
//        }
//        
//        // Get current block to execute
//        Long currentBlockId = session.getCurrentBlockId();
//        if (currentBlockId == null) {
//            // Start from first block
//            currentBlockId = getFirstBlockId(chatbotId);
//        }
//        
//        if (currentBlockId == null) {
//            throw new RuntimeException("No blocks found for chatbot");
//        }
//        
//        // Load and execute block
//        Block currentBlock = blockRepository.findById(currentBlockId)
//                .orElseThrow(() -> new RuntimeException("Block not found: " ));
//        
//        // Parse children from content
//        List<Map<String, Object>> children = parseChildren(currentBlock.getContent());
//        
//        // Build response
//        ChatExecutionResponse response = buildResponse(session, currentBlock, children);
//        
//        // Update session
//        updateSession(session, currentBlock);
//        
//        return response;
//    }
//
//    /**
//     * Parse children from JSON content
//     */
//    private List<Map<String, Object>> parseChildren(String content) {
//        if (content == null || content.trim().isEmpty()) {
//            return new ArrayList<>();
//        }
//        
//        try {
//            // Check if content is JSON array
//            if (content.trim().startsWith("[")) {
//                return objectMapper.readValue(content, 
//                    new TypeReference<List<Map<String, Object>>>() {});
//            } else {
//                // Plain text content - create single text child
//                Map<String, Object> child = new LinkedHashMap<>();
//                child.put("fileName", null);
//                child.put("type", "text");
//                child.put("content", content);
//                child.put("url", null);
//                child.put("order", 0);
//                return Arrays.asList(child);
//            }
//        } catch (Exception e) {
//            log.error("Failed to parse children JSON: {}", e.getMessage());
//            // Fallback to plain text
//            Map<String, Object> child = new LinkedHashMap<>();
//            child.put("fileName", null);
//            child.put("type", "text");
//            child.put("content", content);
//            child.put("url", null);
//            child.put("order", 0);
//            return Arrays.asList(child);
//        }
//    }
//
//    /**
//     * Build chat execution response
//     */
//    private ChatExecutionResponse buildResponse(ChatSession session, Block block, 
//            List<Map<String, Object>> children) {
//        
//        ChatExecutionResponse response = new ChatExecutionResponse();
//        response.setSessionId(session.getSessionId());
//        response.setCurrentBlockId(block.getId());
//        response.setNextBlockId(block.getNextBlockId());
//        response.setBlockType(block.getBlockType().toString());
//        
//        List<ChatMessage> messages = new ArrayList<>();
//        boolean waitingForInput = false;
//        String currentQuestion = null;
//        String currentVariableName = null;
//        
//        // Process children in order
//        for (Map<String, Object> child : children) {
//            String type = (String) child.get("type");
//            String content = (String) child.get("content");
//            String url = (String) child.get("url");
//            String fileName = (String) child.get("fileName");
//            Integer order = (Integer) child.get("order");
//            
//            // Replace variables in content
//            if (content != null) {
//                content = replaceVariables(content, session.getVariables());
//            }
//            
//            switch (type.toLowerCase()) {
//                case "text":
//                    ChatMessage textMsg = new ChatMessage();
//                    textMsg.setType("text");
//                    textMsg.setContent(content);
//                    textMsg.setOrder(order);
//                    messages.add(textMsg);
//                    break;
//                    
//                case "image":
//                    ChatMessage imgMsg = new ChatMessage();
//                    imgMsg.setType("image");
//                    imgMsg.setUrl(url);
//                    imgMsg.setFileName(fileName);
//                    imgMsg.setOrder(order);
//                    messages.add(imgMsg);
//                    break;
//                    
//                case "video":
//                    ChatMessage vidMsg = new ChatMessage();
//                    vidMsg.setType("video");
//                    vidMsg.setUrl(url);
//                    vidMsg.setFileName(fileName);
//                    vidMsg.setOrder(order);
//                    messages.add(vidMsg);
//                    break;
//                    
//                case "gif":
//                    ChatMessage gifMsg = new ChatMessage();
//                    gifMsg.setType("gif");
//                    gifMsg.setUrl(url);
//                    gifMsg.setFileName(fileName);
//                    gifMsg.setOrder(order);
//                    messages.add(gifMsg);
//                    break;
//                    
//                case "question":
//                    // Only show question if we haven't received input yet
//                    if (!session.isWaitingForInput()) {
//                        ChatMessage qMsg = new ChatMessage();
//                        qMsg.setType("question");
//                        qMsg.setContent(content);
//                        qMsg.setOrder(order);
//                        messages.add(qMsg);
//                        
//                        waitingForInput = true;
//                        currentQuestion = content;
//                        
//                        // Look ahead for variable name
//                        if (order + 1 < children.size()) {
//                            Map<String, Object> nextChild = children.get(order + 1);
//                            if ("variable".equals(nextChild.get("type"))) {
//                                String varContent = (String) nextChild.get("content");
//                                currentVariableName = extractVariableName(varContent);
//                            }
//                        }
//                        
//                        // Stop processing after first unanswered question
//                        break;
//                    }
//                    break;
//                    
//                case "variable":
//                    // Variable is handled when processing question
//                    // Or executed directly if no question before it
//                    if (!waitingForInput) {
//                        String varContent = content;
//                        String[] parts = varContent.split("=", 2);
//                        if (parts.length == 2) {
//                            String varName = parts[0].trim();
//                            String varValue = parts[1].trim();
//                            
//                            // Replace variables in value
//                            varValue = replaceVariables(varValue, session.getVariables());
//                            
//                            // Store variable
//                            session.getVariables().put(varName, varValue);
//                        }
//                    }
//                    break;
//                    
//                default:
//                    log.warn("Unknown child type: {}", type);
//            }
//            
//            // Stop if waiting for input
//            if (waitingForInput) {
//                break;
//            }
//        }
//        
//        response.setMessages(messages);
//        response.setWaitingForInput(waitingForInput);
//        response.setCurrentQuestion(currentQuestion);
//        response.setCurrentVariableName(currentVariableName);
//        response.setVariables(session.getVariables());
//        response.setConversationEnd(block.getNextBlockId() == null && !waitingForInput);
//        
//        return response;
//    }
//
//    /**
//     * Handle user input
//     */
//    private void handleUserInput(ChatSession session, String userInput) {
//        if (session.getCurrentVariableName() != null) {
//            // Store user input as variable
//            session.getVariables().put(session.getCurrentVariableName(), userInput);
//            session.setCurrentVariableName(null);
//            session.setWaitingForInput(false);
//            
//            log.info("Stored variable: {} = {}", session.getCurrentVariableName(), userInput);
//        }
//    }
//
//    /**
//     * Extract variable name from content like "userName=continue"
//     */
//    private String extractVariableName(String varContent) {
//        if (varContent == null) return null;
//        String[] parts = varContent.split("=", 2);
//        return parts.length > 0 ? parts[0].trim() : null;
//    }
//
//    /**
//     * Replace variables in content like {{userName}}
//     */
//    private String replaceVariables(String content, Map<String, String> variables) {
//        if (content == null || variables == null || variables.isEmpty()) {
//            return content;
//        }
//        
//        String result = content;
//        for (Map.Entry<String, String> entry : variables.entrySet()) {
//            String placeholder = "{{" + entry.getKey() + "}}";
//            result = result.replace(placeholder, entry.getValue());
//        }
//        
//        return result;
//    }
//
//    /**
//     * Get or create chat session
//     */
//    private ChatSession getOrCreateSession(Long chatbotId, String sessionId) {
//        if (sessionId != null) {
//            return sessionRepository.findBySessionId(sessionId)
//                    .orElseThrow(() -> new RuntimeException("Session not found or expired"));
//        }
//        
//        // Create new session
//        ChatSession session = new ChatSession();
//        session.setSessionId(UUID.randomUUID().toString());
//        session.setChatbotId(chatbotId);
//        session.setCurrentBlockId(null);
//        session.setVariables(new HashMap<>());
//        session.setWaitingForInput(false);
//        session.setCreatedAt(LocalDateTime.now());
//        session.setLastAccessedAt(LocalDateTime.now());
//        
//        return sessionRepository.save(session);
//    }
//
//    /**
//     * Get first block ID of chatbot
//     */
//    private Long getFirstBlockId(Long chatbotId) {
//        return blockRepository.findFirstByChatbotIdOrderByBlockOrderAsc(chatbotId)
//                .map(Block::getId)
//                .orElse(null);
//    }
//
//    /**
//     * Update session after execution
//     */
//    private void updateSession(ChatSession session, Block currentBlock) {
//        // Move to next block if not waiting for input
//        if (!session.isWaitingForInput() && currentBlock.getNextBlockId() != null) {
//            session.setCurrentBlockId(currentBlock.getNextBlockId());
//        } else {
//            session.setCurrentBlockId(currentBlock.getId());
//        }
//        
//        session.setLastAccessedAt(LocalDateTime.now());
//        sessionRepository.save(session);
//    }
//}
