package com.typebot.service;

import com.typebot.model.*;import com.typebot.Enum.BlockType;
import com.typebot.dto.*;
import com.typebot.repository.*;
import com.typebot.security.AuthUtils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import java.util.*;

@Slf4j
@Service
@Transactional
public class ChatbotService {

	
    @Autowired
    private ChatbotRepository chatbotRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BlockRepository blockRepository;

    @Autowired
    private ResultRepository resultRepository;

    @Autowired
    private AnalyticsService analyticsService;
 
    
//    @Autowired
//    private LogicBlockRepository logicBlockRepository;
    
    
    @Autowired
    AuthUtils  authUtils;
    
    private Map<String, Map<String, Object>> sessionVariables = new ConcurrentHashMap<>();

    /**
     * Get all chatbots for current user
     * @throws Exception 
     */
    public List<ChatbotDTO> getAllChatbots() throws Exception {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email);
           if(user.getEmail()==null) {
        	   throw new Exception("NOT FOUND");
           }
        
        return chatbotRepository.findByCreator(user).stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }

    /**
     * Get chatbot by ID
     */
//    @Cacheable(value = "chatbots", key = "#id")
    public ChatbotDTO getChatbotById(Long id) {
        Chatbot chatbot = chatbotRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Chatbot not found"));
        
        // Increment view count
        chatbot.setViews(chatbot.getViews() + 1);
        chatbotRepository.save(chatbot);
        
        return convertToDTO(chatbot);
    }

    /**
     * Create new chatbot
     * @throws Exception 
     */
//    @CacheEvict(value = "chatbots", allEntries = true)
    public ChatbotDTO createChatbot(CreateChatbotRequest request) throws Exception {
    	try {
    		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    	    if (authentication == null || authentication.getName() == null) {
    	        throw new Exception("User not authenticated");
    	    }
//        String email = SecurityContextHolder.getContext().getAuthentication().getName();
    	   String email = authentication.getName();
        System.out.println(email + "get email");
        User user = userRepository.findByEmail(email);
        		if(user.getEmail()==null) {
             	   throw new Exception("NOT FOUND");
                }
    	
//    	  User user = authUtils.getCurrentUser();

        Chatbot chatbot = Chatbot.builder()
            .name(request.getName())
            .description(request.getDescription())
            .workspace(workspace)
            .creator(user)
            .theme("{}")
            .isPublished(false)
            .views(0L)
            .build();

        Chatbot saved = chatbotRepository.save(chatbot);
        log.info("Created new chatbot with ID: {}", saved.getId());
        
        return convertToDTO(saved);
		} catch (Exception e) {
		    throw new Exception(e.getMessage());
		}
    }
    	  
    
//    @CacheEvict(value = "chatbots", allEntries = true)
// // ChatbotService.java
//    public ChatbotDTO createChatbot(CreateChatbotRequest request) throws Exception {
//        User user = authUtils.getCurrentUser(); 
//        if (user == null) throw new Exception("User not authenticated");
//
//        Chatbot chatbot = Chatbot.builder()
//                .name(request.getName())
//                .description(request.getDescription())
//                .creator(user)
//                .theme("{}")
//                .isPublished(false)
//                .views(0L)
//                .build();
//
//        Chatbot saved = chatbotRepository.save(chatbot);
//        return convertToDTO(saved);
//    }


//    @CacheEvict(value = "chatbots", allEntries = true)
//    public ChatbotDTO createChatbot(CreateChatbotRequest request) throws Exception {
//        // Get authenticated user
//        User user = authUtils.getCurrentUser();
//
//        Chatbot chatbot = Chatbot.builder()
//            .name(request.getName())
//            .description(request.getDescription())
//            .creator(user)
//            .theme("{}")
//            .isPublished(false)
//            .views(0L)
//            .build();
//
//        Chatbot saved = chatbotRepository.save(chatbot);
//        log.info("Created new chatbot with ID: {}", saved.getId());
//
//        return convertToDTO(saved);
//    }

    /**
     * Update chatbot
     */
    @CacheEvict(value = "chatbots", key = "#id")
    public ChatbotDTO updateChatbot(Long id, UpdateChatbotRequest request) {
        Chatbot chatbot = chatbotRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Chatbot not found"));

        if (request.getName() != null) chatbot.setName(request.getName());
        if (request.getDescription() != null) chatbot.setDescription(request.getDescription());
        if (request.getTheme() != null) chatbot.setTheme(request.getTheme());

        Chatbot updated = chatbotRepository.save(chatbot);
        log.info("Updated chatbot with ID: {}", id);
        
        return convertToDTO(updated);
    }

    /**
     * Delete chatbot
     */
    @CacheEvict(value = "chatbots", allEntries = true)
    public   ChatbotDTO deleteChatbot(Long id) {
        Chatbot chatbot = chatbotRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Chatbot not found"));
        
        chatbotRepository.delete(chatbot);
        log.info("Deleted chatbot with ID: {}", id);
		return null;
    }

    /**
     * Publish chatbot
     */
    @CacheEvict(value = "chatbots", key = "#id")
    public ChatbotDTO publishChatbot(Long id) {
        Chatbot chatbot = chatbotRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Chatbot not found"));

        chatbot.setIsPublished(true);
        Chatbot published = chatbotRepository.save(chatbot);
        
        log.info("Published chatbot with ID: {}", id);
        return convertToDTO(published);
    }

    /**
     * Get analytics for chatbot
     */
    public AnalyticsDTO getAnalytics(Long chatbotId) {
        List<Result> results = resultRepository.findByChatbotId(chatbotId);
        
        long totalSessions = results.size();
        long completedSessions = results.stream()
            .filter(r -> "COMPLETED".equals(r.getStatus()))
            .count();
        
        double completionRate = totalSessions > 0 ? (completedSessions * 100.0) / totalSessions : 0;
        
        return AnalyticsDTO.builder()
            .totalSessions(totalSessions)
            .completedSessions(completedSessions)
            .completionRate(completionRate)
            .build();
    }

    /**
     * Execute block - get next block based on user input
     * @throws Exception 
     */
//    public ExecuteBlockResponse executeBlock(Long chatbotId, ExecuteBlockRequest request) {
//        Chatbot chatbot = chatbotRepository.findById(chatbotId)
//            .orElseThrow(() -> new RuntimeException("Chatbot not found"));
//
//        // Get current block
//        Block currentBlock = blockRepository.findById(request.getBlockId())
//            .orElseThrow(() -> new RuntimeException("Block not found"));
//
//        // Process block logic (simplified)
//        String nextBlockId = currentBlock.getNextBlockId();
//        
//        ExecuteBlockResponse response = new ExecuteBlockResponse();
//        response.setCurrentBlockId(currentBlock.getId());
//        response.setNextBlockId(nextBlockId);
//        response.setBlockType(currentBlock.getBlockType());
//        response.setContent(currentBlock.getContent());
//
//        return response;
//    }
 
    
//    public ExecuteBlockResponse executeBlock(Long chatbotId, ExecuteBlockRequest request) throws Exception {
//        
//    	System.out.println(request.getBlockId()+"   blockId");
//        // Get or create session variables
//        Map<String, Object> variables = sessionVariables.getOrDefault(
//            request.getSessionId(), 
//            new HashMap<>()
//        );
//        
//        // Get current block
//        Block currentBlock = blockRepository.findById(request.getBlockId())
//                .orElseThrow(() -> new Exception("Block not found"));
//        
//        // Save user input to session
//        if (request.getUserInput() != null) {
//            variables.put("input", request.getUserInput());
//        }
//        
//        // Get next block ID
//        Long nextBlockId = currentBlock.getTrueBlockId();
//        
//        // Check if next block is a logic block
//        Optional<Block> logicBlock = blockRepository.findById(nextBlockId);
//        
//        if (logicBlock.isPresent()) {
//        	Block block=logicBlock.get();
//        	System.out.println(block.getBlockType()+"block Id get");
//            // Execute logic
//            if (block.getBlockType() == BlockType.SET_VARIABLE ) {
//                // Save variable
//                String varName = block.getVariableName();
//                String varValue = block.getVariableValue();
//                
//                // Replace {{input}} with actual input
////                if (varValue.equals("{{input}}")) {
//                if("{{input}}".equals(varValue)) {
//                    variables.put(varName, request.getUserInput());
//                } else {
//                    variables.put(varName, varValue);
//                }
//                
//                // Go to next block	
//                nextBlockId = block.getTrueBlockId();
//            }
//        }
//        
//        // Save session variables
//        sessionVariables.put(request.getSessionId(), variables);
//        
//        // Get actual content block
//        Block nextBlock = blockRepository.findById(nextBlockId)
//                .orElseThrow(() -> new Exception("Block not found"));
//        
//        // Replace variables in content
//        String content = nextBlock.getContent();
//        for (Map.Entry<String, Object> entry : variables.entrySet()) {
//            content = content.replace("{{" + entry.getKey() + "}}", 
//                    String.valueOf(entry.getValue()));
//        }
//        
//        // Build response
//        ExecuteBlockResponse response = ExecuteBlockResponse.builder()
//                .nextBlockId(String.valueOf(nextBlock.getId()))
//                .blockType(nextBlock.getBlockType())
//                .content(content)
//                .isConversationEnd(nextBlock.getNextBlockId() == null || 
//                        nextBlock.getNextBlockId()==0)
//                .build();
//        
//        return response;
//    }

    
// private Map<String, Map<String, Object>> sessionVariables = new ConcurrentHashMap<>();
    
//    public ExecuteBlockResponse executeBlock(Long chatbotId, ExecuteBlockRequest request) throws Exception {
//        
//        // Get session variables
//        Map<String, Object> variables = sessionVariables.computeIfAbsent(
//            request.getSessionId(),
//            k -> new HashMap<>()
//        );
//        
//        // Get current block
//        Block currentBlock = blockRepository.findById(request.getBlockId())
//                .orElseThrow(() -> new Exception("Block not found"));
//        
//        // Save user input
//        if (request.getUserInput() != null && !request.getUserInput().isEmpty()) {
//            variables.put("input", request.getUserInput());
//        }
//        
//        // Get next block ID
//        Long nextBlockId = currentBlock.getNextBlockId();
//        
//        if (nextBlockId == null) {
//            return endConversation();
//        }
//        
//        // Get next block
//        Block nextBlock = blockRepository.findById(nextBlockId)
//                .orElseThrow(() -> new Exception("Next block not found"));
//        
//        // Check if it's a logic block
//        if (isLogicBlock(nextBlock.getBlockType())) {
//            // Execute logic
//            nextBlockId = executeLogic(nextBlock, variables, request.getUserInput());
//            
//            // Get the actual content block after logic
//            nextBlock = blockRepository.findById(nextBlockId)
//                    .orElseThrow(() -> new Exception("Block not found"));
//        }
//        
//        // Replace variables in content
//        String content = replaceVariables(nextBlock.getContent(), variables);
//        
//        // Build response
//        return ExecuteBlockResponse.builder()
//                .nextBlockId(String.valueOf(nextBlock.getId()))
//                .blockType(nextBlock.getBlockType())
//                .content(content)
//                .isConversationEnd(nextBlock.getNextBlockId() == null)
//                .build();
//    }
//    
//    private boolean isLogicBlock(BlockType type) {
//        return type == BlockType.SET_VARIABLE || 
//               type == BlockType.CONDITION || 
//               type == BlockType.SCRIPT ||
//               type == BlockType.REDIRECT ||
//               type == BlockType.AB_TEST;
//    }
//    
    


//    private final ObjectMapper objectMapper = new ObjectMapper();
//    private final Map<String, Integer> sessionStepIndex = new ConcurrentHashMap<>();
//
//    public ExecuteBlockResponse executeBlock(Long chatbotId, ExecuteBlockRequest request) throws Exception {
//        
//        // Get session variables
//        Map<String, Object> variables = sessionVariables.computeIfAbsent(
//            request.getSessionId(),
//            k -> new HashMap<>()
//        );
//        
//        // Get current block
//        Block currentBlock = blockRepository.findById(request.getBlockId())
//                .orElseThrow(() -> new Exception("Block not found"));
//        
//        // Save user input if provided
//        if (request.getUserInput() != null && !request.getUserInput().isEmpty()) {
//            variables.put("input", request.getUserInput());
//        }
//        
//        // Check if it's a composite block FIRST (before checking nextBlockId)
//        if (isCompositeBlock(currentBlock)) {
//            return executeCompositeBlock(currentBlock, variables, request);
//        }
//        
//        // For simple blocks, get next block ID
//        Long nextBlockId = currentBlock.getNextBlockId();
//        
//        if (nextBlockId == null || nextBlockId == 0) {
//            return endConversation();
//        }
//        
//        // Get next block
//        Block nextBlock = blockRepository.findById(nextBlockId)
//                .orElseThrow(() -> new Exception("Next block not found"));
//        
//        // Check if it's a logic block
//        if (isLogicBlock(nextBlock.getBlockType())) {
//            // Execute logic
//            nextBlockId = executeLogic(nextBlock, variables, request.getUserInput());
//            
//            // Get the actual content block after logic
//            nextBlock = blockRepository.findById(nextBlockId)
//                    .orElseThrow(() -> new Exception("Block not found"));
//        }
//        
//        // Handle simple blocks
//        String content = replaceVariables(nextBlock.getContent(), variables);
//        
//        // Build response
//        return ExecuteBlockResponse.builder()
//                .nextBlockId(String.valueOf(nextBlock.getId()))
//                .blockType(nextBlock.getBlockType())
//                .content(content)
//                .isConversationEnd(nextBlock.getNextBlockId() == null || nextBlock.getNextBlockId() == 0)
//                .build();
//    }
//
//    /**
//     * Check if block contains composite content (JSON array of steps)
//     */
//    private boolean isCompositeBlock(Block block) {
//        String content = block.getContent();
//        return content != null && content.trim().startsWith("[");
//    }
//
//    /**
//     * Execute a composite block with multiple steps
//     */
//    private ExecuteBlockResponse executeCompositeBlock(Block block, Map<String, Object> variables, 
//                                                       ExecuteBlockRequest request) throws Exception {
//        
//        String sessionId = request.getSessionId();
//        String stepKey = sessionId + "_" + block.getId();
//        
//        // Parse the content as a list of steps
//        List<BlockStep> steps = objectMapper.readValue(
//            block.getContent(), 
//            new TypeReference<List<BlockStep>>() {}
//        );
//        
//        // Sort steps by order field
//        steps.sort((s1, s2) -> Integer.compare(s1.getOrder(), s2.getOrder()));
//        
//        // Get current step index (default to 0)
//        int currentStepIndex = sessionStepIndex.getOrDefault(stepKey, 0);
//        
//        // Process user input if this is a continuation
//        if (request.getUserInput() != null && !request.getUserInput().isEmpty() && currentStepIndex > 0) {
//            // Find the previous variable step and save the input
//            for (int i = currentStepIndex - 1; i >= 0; i--) {
//                BlockStep step = steps.get(i);
//                if ("variable".equals(step.getType())) {
//                    String varConfig = step.getContent();
//                    String varName = varConfig.split("=")[0].trim();
//                    variables.put(varName, request.getUserInput());
//                    break;
//                }
//            }
//        }
//        
//        // Execute current step
//        if (currentStepIndex < steps.size()) {
//            BlockStep currentStep = steps.get(currentStepIndex);
//            
//            if ("text".equals(currentStep.getType())) {
//                // Display text
//                String textContent = replaceVariables(currentStep.getContent(), variables);
//                sessionStepIndex.put(stepKey, currentStepIndex + 1);
//                
//                return ExecuteBlockResponse.builder()
//                        .nextBlockId(String.valueOf(block.getId())) // Stay on same block
//                        .blockType(BlockType.TEXT)
//                        .content(textContent)
//                        .inputType(null) // No input needed
//                        .isConversationEnd(false)
//                        .build();
//                        
//            } else if ("question".equals(currentStep.getType())) {
//                // Display question and wait for input
//                String questionContent = replaceVariables(currentStep.getContent(), variables);
//                sessionStepIndex.put(stepKey, currentStepIndex + 1);
//                
//                return ExecuteBlockResponse.builder()
//                        .nextBlockId(String.valueOf(block.getId()))
//                        .blockType(BlockType.TEXT)
//                        .content(questionContent)
//                        .inputType("text") // Request user input
//                        .isConversationEnd(false)
//                        .build();
//                        
//            } else if ("variable".equals(currentStep.getType())) {
//                // Variable step - skip to next
//                sessionStepIndex.put(stepKey, currentStepIndex + 1);
//                
//                // Recursively execute next step immediately
//                return executeCompositeBlock(block, variables, 
//                    ExecuteBlockRequest.builder()
//                        .sessionId(sessionId)
//                        .blockId(block.getId())
//                        .userInput(null)
//                        .build());
//            }
//        }
//        
//        // All steps in this block completed
//        sessionStepIndex.remove(stepKey);
//        
//        Long nextBlockId = block.getNextBlockId();
//        
//        // Check if there's a next block
//        if (nextBlockId == null || nextBlockId == 0) {
//            return endConversation();
//        }
//        
//        // Execute the next block
//        ExecuteBlockRequest nextRequest = ExecuteBlockRequest.builder()
//                .sessionId(request.getSessionId())
//                .blockId(nextBlockId)
//                .userInput(null)
//                .build();
//                
//        return executeBlock(block.getChatbot().getId(), nextRequest);
//    }
//
//    private Long executeLogic(Block logicBlock, Map<String, Object> variables, String userInput) {
//        switch (logicBlock.getBlockType()) {
//            case SET_VARIABLE:
//                String varValue = logicBlock.getVariableValue();
//                if ("{{input}}".equals(varValue)) {
//                    variables.put(logicBlock.getVariableName(), userInput);
//                } else {
//                    variables.put(logicBlock.getVariableName(), varValue);
//                }
//                return logicBlock.getNextBlockId();
//            
//            case CONDITION:
//                boolean result = evaluateCondition(logicBlock.getCondition(), variables);
//                return result ? logicBlock.getTrueBlockId() : logicBlock.getFalseBlockId();
//            
//            case REDIRECT:
//                return logicBlock.getNextBlockId();
//            
//            default:
//                return logicBlock.getNextBlockId();
//        }
//    }
//
//    private String replaceVariables(String content, Map<String, Object> variables) {
//        if (content == null) return "";
//        
//        String result = content;
//        for (Map.Entry<String, Object> entry : variables.entrySet()) {
//            result = result.replace("{{" + entry.getKey() + "}}", 
//                    String.valueOf(entry.getValue()));
//        }
//        return result;
//    }
//
//    private ExecuteBlockResponse endConversation() {
//        return ExecuteBlockResponse.builder()
//                .nextBlockId(null)
//                .blockType(BlockType.TEXT)
//                .content("Thank you for chatting with us!")
//                .isConversationEnd(true)
//                .build();
//    }

    /**
     * Check if block contains composite content (JSON array of steps)
     */
//    private boolean isCompositeBlock(Block block) {
//        String content = block.getContent();
//        return content != null && content.trim().startsWith("[");
//    }
//
// 
//    private Long executeLogic(Block logicBlock, Map<String, Object> variables, String userInput) {
//        switch (logicBlock.getBlockType()) {
//            case SET_VARIABLE:
//                String varValue = logicBlock.getVariableValue();
//                if ("{{input}}".equals(varValue)) {
//                    variables.put(logicBlock.getVariableName(), userInput);
//                } else {
//                    variables.put(logicBlock.getVariableName(), varValue);
//                }
//                return logicBlock.getNextBlockId();
//            
//            case CONDITION:
//                boolean result = evaluateCondition(logicBlock.getCondition(), variables);
//                return result ? logicBlock.getTrueBlockId() : logicBlock.getFalseBlockId();
//            
//            case REDIRECT:
//                return logicBlock.getNextBlockId();
//            
//            default:
//                return logicBlock.getNextBlockId();
//        }
//    }
//    
//    private String replaceVariables(String content, Map<String, Object> variables) {
//        if (content == null) return "";
//        
//        String result = content;
//        for (Map.Entry<String, Object> entry : variables.entrySet()) {
//            result = result.replace("{{" + entry.getKey() + "}}", 
//                    String.valueOf(entry.getValue()));
//        }
//        return result;
//    }
    
    private boolean evaluateCondition(String condition, Map<String, Object> variables) {
        // Simple condition evaluation
        // For production, use JavaScript engine
        return true;
    }
    
//    private ExecuteBlockResponse endConversation() {
//        return ExecuteBlockResponse.builder()
//                .isConversationEnd(true)
//                .content("Thank you! Click restart to start again.")
//                .build();
//    }
    /**
     * Get public chatbot details (for public API)
     * @throws Exception 
     */
    public ChatbotPublicDTO getPublicChatbotDetails(Long chatbotId) throws Exception {
        Chatbot chatbot = chatbotRepository.findById(chatbotId)
            .orElseThrow(() -> new Exception("Chatbot not found"));

        if (!chatbot.getIsPublished()) {
            throw new Exception("Chatbot is not published");
        }

        return ChatbotPublicDTO.builder()
            .id(chatbot.getId())
            .name(chatbot.getName())
            .theme(chatbot.getTheme())
            .blocks(blockRepository.findByChatbot(chatbot).stream()
                .map(this::convertBlockToDTO)
                .collect(Collectors.toList()))
            .build();
    }

    /**
     * Convert Chatbot to DTO
     */
    private ChatbotDTO convertToDTO(Chatbot chatbot) {
        return ChatbotDTO.builder()
            .id(chatbot.getId())
            .name(chatbot.getName())
            .description(chatbot.getDescription())
            .isPublished(chatbot.getIsPublished())
            .theme(chatbot.getTheme())
            .views(chatbot.getViews())
            .createdAt(chatbot.getCreatedAt())
            .updatedAt(chatbot.getUpdatedAt())
            .build();
    }

    /**
     * Convert Block to DTO
     */
    private BlockDTO convertBlockToDTO(Block block) {
        return BlockDTO.builder()
            .id(block.getId())
            .blockOrder(block.getBlockOrder())
            .blockType(block.getBlockType())
            .content(block.getContent())
            .nextBlockId(block.getNextBlockId())
            .build();
    }
    
    /**
     * Replace all {{variableName}} placeholders in content with actual values
     * 
     * Example:
     * content = "Hello {{userName}}, your email is {{userEmail}}"
     * variables = {userName: "Raja", userEmail: "raja@example.com"}
     * Result = "Hello Raja, your email is raja@example.com"
     */
//    private String replaceVariables(String content, Map<String, Object> variables) {
//        // Handle null content
//        if (content == null || content.isEmpty()) {
//            return "";
//        }
//        
//        // Handle empty variables
//        if (variables == null || variables.isEmpty()) {
//            return content;
//        }
//        
//        String result = content;
//        
//        // Replace each variable
//        for (Map.Entry<String, Object> entry : variables.entrySet()) {
//            String placeholder = "{{" + entry.getKey() + "}}";
//            String value = String.valueOf(entry.getValue());
//            
//            result = result.replace(placeholder, value);
//        }
//        
//        return result;
//    }
    
    private boolean isLogicBlock(BlockType type) {
        return type == BlockType.SET_VARIABLE || 
               type == BlockType.CONDITION || 
               type == BlockType.SCRIPT ||
               type == BlockType.REDIRECT ||
               type == BlockType.AB_TEST;
    }
    
//    private final ObjectMapper objectMapper = new ObjectMapper();
//    private final Map<String, Integer> sessionStepIndex = new ConcurrentHashMap<>();
//
//    public ExecuteBlockResponse executeBlock(Long chatbotId, ExecuteBlockRequest request) throws Exception {
//        
//        // Get session variables
//        Map<String, Object> variables = sessionVariables.computeIfAbsent(
//            request.getSessionId(),
//            k -> new HashMap<>()
//        );
//        
//        // Get current block
//        Block currentBlock = blockRepository.findById(request.getBlockId())
//                .orElseThrow(() -> new Exception("Block not found"));
//        
//        // ✅ Don't save "input" here - let composite block handler do it properly
//        // Variables will be saved with correct names in executeCompositeBlock()
//        
//        // Check if it's a composite block FIRST (before checking nextBlockId)
//        if (isCompositeBlock(currentBlock)) {
//            return executeCompositeBlock(currentBlock, variables, request);
//        }
//        
//        // For simple blocks, get next block ID
//        Long nextBlockId = currentBlock.getNextBlockId();
//        
//        if (nextBlockId == null || nextBlockId == 0) {
//            return endConversation();
//        }
//        
//        // Get next block
//        Block nextBlock = blockRepository.findById(nextBlockId)
//                .orElseThrow(() -> new Exception("Next block not found"));
//        
//        // Check if it's a logic block
//        if (isLogicBlock(nextBlock.getBlockType())) {
//            // Execute logic
//            nextBlockId = executeLogic(nextBlock, variables, request.getUserInput());
//            
//            // Get the actual content block after logic
//            nextBlock = blockRepository.findById(nextBlockId)
//                    .orElseThrow(() -> new Exception("Block not found"));
//        }
//        
//        // Handle simple blocks
//        String content = replaceVariables(nextBlock.getContent(), variables);
//        
//        // Build response
//        return ExecuteBlockResponse.builder()
//                .nextBlockId(String.valueOf(nextBlock.getId()))
//                .blockType(nextBlock.getBlockType())
//                .content(content)
//                .isConversationEnd(nextBlock.getNextBlockId() == null || nextBlock.getNextBlockId() == 0)
//                .build();
//    }
//
//    /**
//     * Check if block contains composite content (JSON array of steps)
//     */
//    private boolean isCompositeBlock(Block block) {
//        String content = block.getContent();
//        return content != null && content.trim().startsWith("[");
//    }
//
//    /**
//     * Execute a composite block with multiple steps
//     */
//    private ExecuteBlockResponse executeCompositeBlock(Block block, Map<String, Object> variables, 
//                                                       ExecuteBlockRequest request) throws Exception {
//        
//        String sessionId = request.getSessionId();
//        String stepKey = sessionId + "_" + block.getId();
//        
//        // Parse the content as a list of steps
//        List<BlockStep> steps = objectMapper.readValue(
//            block.getContent(), 
//            new TypeReference<List<BlockStep>>() {}
//        );
//        
//        // Sort steps by order field
//        steps.sort((s1, s2) -> Integer.compare(s1.getOrder(), s2.getOrder()));
//        
//        // Get current step index (default to 0)
//        int currentStepIndex = sessionStepIndex.getOrDefault(stepKey, 0);
//        
//        log.info("🔍 Current step index: {}, Has user input: {}", currentStepIndex, request.getUserInput() != null);
//        
//        // Process user input if provided
//        if (request.getUserInput() != null && !request.getUserInput().isEmpty()) {
//            log.info("👤 User input received: {}", request.getUserInput());
//            
//            // Look for the most recent variable step BEFORE current index
//            for (int i = currentStepIndex - 1; i >= 0; i--) {
//                BlockStep step = steps.get(i);
//                log.info("🔎 Checking step {}: type={}, content={}", i, step.getType(), step.getContent());
//                
//                if ("variable".equals(step.getType())) {
//                    String varConfig = step.getContent();
//                    // Handle both "varName={{input}}" and "varName=staticValue"
//                    String[] parts = varConfig.split("=", 2);
//                    if (parts.length == 2) {
//                        String varName = parts[0].trim();
//                        String varValue = parts[1].trim();
//                        
//                        // If value is {{input}}, use user's input; otherwise use the static value
//                        if ("{{input}}".equals(varValue)) {
//                            variables.put(varName, request.getUserInput());
//                            log.info("✅ Saved variable from input: {} = {}", varName, request.getUserInput());
//                        } else {
//                            variables.put(varName, varValue);
//                            log.info("✅ Saved static variable: {} = {}", varName, varValue);
//                        }
//                    }
//                    break; // Stop after finding the first variable
//                }
//            }
//        }
//        
//        // Log current variables state
//        log.info("📦 Session variables: {}", variables);
//        
//        // Execute current step
//        if (currentStepIndex < steps.size()) {
//            BlockStep currentStep = steps.get(currentStepIndex);
//            
//            if ("text".equals(currentStep.getType())) {
//                // Display text
//                String textContent = replaceVariables(currentStep.getContent(), variables);
//                sessionStepIndex.put(stepKey, currentStepIndex + 1);
//                
//                log.info("📝 Displaying text (order {}): {}", currentStep.getOrder(), textContent);
//                
//                return ExecuteBlockResponse.builder()
//                        .nextBlockId(String.valueOf(block.getId())) // Stay on same block
//                        .blockType(BlockType.TEXT)
//                        .content(textContent)
//                        .inputType(null) // No input needed
//                        .isConversationEnd(false)
//                        .build();
//                        
//            } else if ("image".equals(currentStep.getType())) {
//                // Display image
//                sessionStepIndex.put(stepKey, currentStepIndex + 1);
//                
//                log.info("🖼️ Displaying image (order {}): {}", currentStep.getOrder(), currentStep.getUrl());
//                
//                return ExecuteBlockResponse.builder()
//                        .nextBlockId(String.valueOf(block.getId()))
//                        .blockType(BlockType.IMAGE)
//                        .content(currentStep.getUrl())  // Image URL
//                        .metadata(Map.of("fileName", currentStep.getFileName() != null ? currentStep.getFileName() : ""))
//                        .inputType(null)
//                        .isConversationEnd(false)
//                        .build();
//                        
//            } else if ("video".equals(currentStep.getType())) {
//                // Display video
//                sessionStepIndex.put(stepKey, currentStepIndex + 1);
//                
//                log.info("🎬 Displaying video (order {}): {}", currentStep.getOrder(), currentStep.getUrl());
//                
//                return ExecuteBlockResponse.builder()
//                        .nextBlockId(String.valueOf(block.getId()))
//                        .blockType(BlockType.VIDEO)
//                        .content(currentStep.getUrl())  // Video URL
//                        .metadata(Map.of("fileName", currentStep.getFileName() != null ? currentStep.getFileName() : ""))
//                        .inputType(null)
//                        .isConversationEnd(false)
//                        .build();
//                        
//            } else if ("gif".equals(currentStep.getType())) {
//                // Display GIF
//                sessionStepIndex.put(stepKey, currentStepIndex + 1);
//                
//                log.info("✨ Displaying GIF (order {}): {}", currentStep.getOrder(), currentStep.getUrl());
//                
//                return ExecuteBlockResponse.builder()
//                        .nextBlockId(String.valueOf(block.getId()))
//                        .blockType(BlockType.GIF)
//                        .content(currentStep.getUrl())  // GIF URL
//                        .metadata(Map.of("fileName", currentStep.getFileName() != null ? currentStep.getFileName() : ""))
//                        .inputType(null)
//                        .isConversationEnd(false)
//                        .build();
//                        
//            } else if ("question".equals(currentStep.getType())) {
//                // Display question and wait for input
//                String questionContent = replaceVariables(currentStep.getContent(), variables);
//                sessionStepIndex.put(stepKey, currentStepIndex + 1);
//                
//                return ExecuteBlockResponse.builder()
//                        .nextBlockId(String.valueOf(block.getId()))
//                        .blockType(BlockType.TEXT)
//                        .content(questionContent)
//                        .inputType("text") // Request user input
//                        .isConversationEnd(false)
//                        .build();
//                        
//            } else if ("variable".equals(currentStep.getType())) {
//                // Variable step - skip to next
//                sessionStepIndex.put(stepKey, currentStepIndex + 1);
//                
//                // Recursively execute next step immediately
//                return executeCompositeBlock(block, variables, 
//                    ExecuteBlockRequest.builder()
//                        .sessionId(sessionId)
//                        .blockId(block.getId())
//                        .userInput(null)
//                        .build());
//            }
//        }
//        
//        // All steps in this block completed
//        sessionStepIndex.remove(stepKey);
//        
//        Long nextBlockId = block.getNextBlockId();
//        
//        // Check if there's a next block
//        if (nextBlockId == null || nextBlockId == 0) {
//            return endConversation();
//        }
//        
//        // Execute the next block
//        ExecuteBlockRequest nextRequest = ExecuteBlockRequest.builder()
//                .sessionId(request.getSessionId())
//                .blockId(nextBlockId)
//                .userInput(null)
//                .build();
//                
//        return executeBlock(block.getChatbot().getId(), nextRequest);
//    }
//
//    private Long executeLogic(Block logicBlock, Map<String, Object> variables, String userInput) {
//        switch (logicBlock.getBlockType()) {
//            case SET_VARIABLE:
//                String varValue = logicBlock.getVariableValue();
//                if ("{{input}}".equals(varValue)) {
//                    variables.put(logicBlock.getVariableName(), userInput);
//                } else {
//                    variables.put(logicBlock.getVariableName(), varValue);
//                }
//                return logicBlock.getNextBlockId();
//            
//            case CONDITION:
//                boolean result = evaluateCondition(logicBlock.getCondition(), variables);
//                return result ? logicBlock.getTrueBlockId() : logicBlock.getFalseBlockId();
//            
//            case REDIRECT:
//                return logicBlock.getNextBlockId();
//            
//            default:
//                return logicBlock.getNextBlockId();
//        }
//    }
//
//    private String replaceVariables(String content, Map<String, Object> variables) {
//        if (content == null) return "";
//        
//        String result = content;
//        for (Map.Entry<String, Object> entry : variables.entrySet()) {
//            String placeholder = "{{" + entry.getKey() + "}}";
//            String value = String.valueOf(entry.getValue());
//            result = result.replace(placeholder, value);
//            
//            // Optional: Log for debugging
//            if (content.contains(placeholder)) {
//                log.debug("🔄 Replacing {} with {}", placeholder, value);
//            }
//        }
//        
//        log.debug("✨ Final content: {}", result);
//        return result;
//    }
//
//    private ExecuteBlockResponse endConversation() {
//        return ExecuteBlockResponse.builder()
//                .nextBlockId(null)
//                .blockType(BlockType.TEXT)
//                .content("Thank you for chatting with us!")
//                .isConversationEnd(true)
//                .build();
//    }
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<String, Integer> sessionStepIndex = new ConcurrentHashMap<>();

    public ExecuteBlockResponse executeBlock(Long chatbotId, ExecuteBlockRequest request) throws Exception {
        
        // Get session variables
        Map<String, Object> variables = sessionVariables.computeIfAbsent(
            request.getSessionId(),
            k -> new HashMap<>()
        );
        
        // Get current block
        Block currentBlock = blockRepository.findById(request.getBlockId())
                .orElseThrow(() -> new Exception("Block not found"));
        
        // ✅ Don't save "input" here - let composite block handler do it properly
        // Variables will be saved with correct names in executeCompositeBlock()
        
        // Check if it's a composite block FIRST (before checking nextBlockId)
        if (isCompositeBlock(currentBlock)) {
            return executeCompositeBlock(currentBlock, variables, request);
        }
        
        // For simple blocks, get next block ID
        Long nextBlockId = currentBlock.getNextBlockId();
        
        if (nextBlockId == null || nextBlockId == 0) {
            return endConversation();
        }
        
        // Get next block
        Block nextBlock = blockRepository.findById(nextBlockId)
                .orElseThrow(() -> new Exception("Next block not found"));
        
        // Check if it's a logic block
        if (isLogicBlock(nextBlock.getBlockType())) {
            // Execute logic
            nextBlockId = executeLogic(nextBlock, variables, request.getUserInput());
            
            // Get the actual content block after logic
            nextBlock = blockRepository.findById(nextBlockId)
                    .orElseThrow(() -> new Exception("Block not found"));
        }
        
        // Handle simple blocks
        String content = replaceVariables(nextBlock.getContent(), variables);
        
        // Build response
        return ExecuteBlockResponse.builder()
                .nextBlockId(String.valueOf(nextBlock.getId()))
                .blockType(nextBlock.getBlockType())
                .content(content)
                .isConversationEnd(nextBlock.getNextBlockId() == null || nextBlock.getNextBlockId() == 0)
                .build();
    }

    /**
     * Check if block contains composite content (JSON array of steps)
     */
    private boolean isCompositeBlock(Block block) {
        String content = block.getContent();
        return content != null && content.trim().startsWith("[");
    }

    /**
     * Execute a composite block with multiple steps
     */
    private ExecuteBlockResponse executeCompositeBlock(Block block, Map<String, Object> variables, 
                                                       ExecuteBlockRequest request) throws Exception {
        
        String sessionId = request.getSessionId();
        String stepKey = sessionId + "_" + block.getId();
        
        // Parse the content as a list of steps
        List<BlockStep> steps = objectMapper.readValue(
            block.getContent(), 
            new TypeReference<List<BlockStep>>() {}
        );
        
        // Sort steps by order field
        steps.sort((s1, s2) -> Integer.compare(s1.getOrder(), s2.getOrder()));
        
        // Get current step index (default to 0)
        int currentStepIndex = sessionStepIndex.getOrDefault(stepKey, 0);
        
        log.info("🔍 Current step index: {}, Has user input: {}", currentStepIndex, request.getUserInput() != null);
        
        // Process user input if provided AND previous step expects input
        if (request.getUserInput() != null && !request.getUserInput().isEmpty() && currentStepIndex > 0) {
            log.info("👤 User input received: {}", request.getUserInput());
            
            // Look for the most recent variable step BEFORE current index
            boolean variableSaved = false;
            for (int i = currentStepIndex - 1; i >= 0; i--) {
                BlockStep step = steps.get(i);
                log.info("🔎 Checking step {}: type={}, content={}", i, step.getType(), step.getContent());
                
                if ("variable".equals(step.getType())) {
                    String varConfig = step.getContent();
                    // Handle both "varName={{input}}" and "varName=staticValue"
                    String[] parts = varConfig.split("=", 2);
                    if (parts.length == 2) {
                        String varName = parts[0].trim();
                        String varValue = parts[1].trim();
                        
                        // If value is {{input}}, use user's input; otherwise use the static value
                        if ("{{input}}".equals(varValue)) {
                            variables.put(varName, request.getUserInput());
                            log.info("✅ Saved variable from input: {} = {}", varName, request.getUserInput());
                            variableSaved = true;
                        } else {
                            variables.put(varName, varValue);
                            log.info("✅ Saved static variable: {} = {}", varName, varValue);
                            variableSaved = true;
                        }
                    }
                    break; // Stop after finding the first variable
                } else if ("image".equals(step.getType()) || "video".equals(step.getType()) || "gif".equals(step.getType())) {
                    // If previous step was media, ignore user input (shouldn't happen)
                    log.warn("⚠️ Received user input after media step - ignoring input");
                    break;
                }
            }
            
            if (!variableSaved && request.getUserInput() != null) {
                log.warn("⚠️ User input provided but no variable step found to save it!");
            }
        }
        
        // Log current variables state
        log.info("📦 Session variables: {}", variables);
        
        // Execute current step
        if (currentStepIndex < steps.size()) {
            BlockStep currentStep = steps.get(currentStepIndex);
            
            if ("text".equals(currentStep.getType())) {
                // Display text
                String textContent = replaceVariables(currentStep.getContent(), variables);
                sessionStepIndex.put(stepKey, currentStepIndex + 1);
                
                log.info("📝 Displaying text (order {}): {}", currentStep.getOrder(), textContent);
                
                return ExecuteBlockResponse.builder()
                        .nextBlockId(String.valueOf(block.getId())) // Stay on same block
                        .blockType(BlockType.TEXT)
                        .content(textContent)
                        .inputType(null) // No input needed
                        .isConversationEnd(false)
                        .build();
                        
            } else if ("image".equals(currentStep.getType())) {
                // Display image
                sessionStepIndex.put(stepKey, currentStepIndex + 1);
                
                log.info("🖼️ Displaying image (order {}): {}", currentStep.getOrder(), currentStep.getUrl());
                
                return ExecuteBlockResponse.builder()
                        .nextBlockId(String.valueOf(block.getId()))
                        .blockType(BlockType.IMAGE)
                        .content(currentStep.getUrl())  // Image URL
                        .metadata(Map.of("fileName", currentStep.getFileName() != null ? currentStep.getFileName() : ""))
                        .inputType(null)
                        .isConversationEnd(false)
                        .build();
                        
            } else if ("video".equals(currentStep.getType())) {
                // Display video
                sessionStepIndex.put(stepKey, currentStepIndex + 1);
                
                log.info("🎬 Displaying video (order {}): {}", currentStep.getOrder(), currentStep.getUrl());
                
                return ExecuteBlockResponse.builder()
                        .nextBlockId(String.valueOf(block.getId()))
                        .blockType(BlockType.VIDEO)
                        .content(currentStep.getUrl())  // Video URL
                        .metadata(Map.of("fileName", currentStep.getFileName() != null ? currentStep.getFileName() : ""))
                        .inputType(null)
                        .isConversationEnd(false)
                        .build();
                        
            } else if ("gif".equals(currentStep.getType())) {
                // Display GIF
                sessionStepIndex.put(stepKey, currentStepIndex + 1);
                
                log.info("✨ Displaying GIF (order {}): {}", currentStep.getOrder(), currentStep.getUrl());
                
                return ExecuteBlockResponse.builder()
                        .nextBlockId(String.valueOf(block.getId()))
                        .blockType(BlockType.GIF)
                        .content(currentStep.getUrl())  // GIF URL
                        .metadata(Map.of("fileName", currentStep.getFileName() != null ? currentStep.getFileName() : ""))
                        .inputType(null)
                        .isConversationEnd(false)
                        .build();
                        
            } else if ("question".equals(currentStep.getType())) {
                // Display question and wait for input
                String questionContent = replaceVariables(currentStep.getContent(), variables);
                sessionStepIndex.put(stepKey, currentStepIndex + 1);
                
                return ExecuteBlockResponse.builder()
                        .nextBlockId(String.valueOf(block.getId()))
                        .blockType(BlockType.TEXT)
                        .content(questionContent)
                        .inputType("text") // Request user input
                        .isConversationEnd(false)
                        .build();
                        
            } else if ("variable".equals(currentStep.getType())) {
                // Variable step - skip to next
                sessionStepIndex.put(stepKey, currentStepIndex + 1);
                
                // Recursively execute next step immediately
                return executeCompositeBlock(block, variables, 
                    ExecuteBlockRequest.builder()
                        .sessionId(sessionId)
                        .blockId(block.getId())
                        .userInput(null)
                        .build());
            }
        }
        
        // All steps in this block completed
        sessionStepIndex.remove(stepKey);
        
        Long nextBlockId = block.getNextBlockId();
        
        // Check if there's a next block
        if (nextBlockId == null || nextBlockId == 0) {
            return endConversation();
        }
        
        // Execute the next block
        ExecuteBlockRequest nextRequest = ExecuteBlockRequest.builder()
                .sessionId(request.getSessionId())
                .blockId(nextBlockId)
                .userInput(null)
                .build();
                
        return executeBlock(block.getChatbot().getId(), nextRequest);
    }

    private Long executeLogic(Block logicBlock, Map<String, Object> variables, String userInput) {
        switch (logicBlock.getBlockType()) {
            case SET_VARIABLE:
                String varValue = logicBlock.getVariableValue();
                if ("{{input}}".equals(varValue)) {
                    variables.put(logicBlock.getVariableName(), userInput);
                } else {
                    variables.put(logicBlock.getVariableName(), varValue);
                }
                return logicBlock.getNextBlockId();
            
            case CONDITION:
                boolean result = evaluateCondition(logicBlock.getCondition(), variables);
                return result ? logicBlock.getTrueBlockId() : logicBlock.getFalseBlockId();
            
            case REDIRECT:
                return logicBlock.getNextBlockId();
            
            default:
                return logicBlock.getNextBlockId();
        }
    }

    private String replaceVariables(String content, Map<String, Object> variables) {
        if (content == null) return "";
        
        String result = content;
        for (Map.Entry<String, Object> entry : variables.entrySet()) {
            String placeholder = "{{" + entry.getKey() + "}}";
            String value = String.valueOf(entry.getValue());
            result = result.replace(placeholder, value);
            
            // Optional: Log for debugging
            if (content.contains(placeholder)) {
                log.debug("🔄 Replacing {} with {}", placeholder, value);
            }
        }
        
        log.debug("✨ Final content: {}", result);
        return result;
    }

    private ExecuteBlockResponse endConversation() {
        return ExecuteBlockResponse.builder()
                .nextBlockId(null)
                .blockType(BlockType.TEXT)
                .content("Thank you for chatting with us!")
                .isConversationEnd(true)
                .build();
    }
    
}
