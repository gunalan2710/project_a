package com.typebot.service;

import org.graalvm.polyglot.Context;

import com.typebot.Enum.BlockType;
import com.typebot.dto.*;
import com.typebot.model.*;
import com.typebot.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.graalvm.polyglot.Value;
import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;

@Slf4j
@Service
public class LogicService {
    
//    @Autowired
//    private LogicBlockRepository logicBlockRepository;
	
	@Autowired
    private BlockRepository blockRepository;
    
    @Autowired
    private ChatbotRepository chatbotRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    private final ScriptEngine scriptEngine;
    private final Random random;
    
    public LogicService() {
        ScriptEngineManager manager = new ScriptEngineManager();
        this.scriptEngine = manager.getEngineByName("JavaScript");
        this.random = new Random();
    }
    
    /**
     * Get all logic blocks for a chatbot
     */
    public List<BlockDTO> getLogicBlocksByChatbot(Long chatbotId) {
        verifyOwnership(chatbotId);
        
        return blockRepository.findByChatbotIdOrderByBlockOrder(chatbotId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Get specific logic block
     */
    public BlockDTO getLogicBlock(Long logicId) {
        Block logic = blockRepository.findById(logicId)
                .orElseThrow(() -> new RuntimeException("Logic block not found"));
        
        verifyOwnership(logic.getChatbot().getId());
        
        return convertToDTO(logic);
    }
    
    /**
     * Create conditional logic
     */
    @Transactional
    public BlockDTO createCondition(CreateConditionRequest request) {
        verifyOwnership(request.getChatbotId());
        
        Chatbot chatbot = chatbotRepository.findById(request.getChatbotId())
                .orElseThrow(() -> new RuntimeException("Chatbot not found"));
        
        Block logic =Block.builder()
                .chatbot(chatbot)
                .blockType(BlockType.CONDITION)
//                .name(request.getName())
                .blockOrder(request.getBlockOrder())
                .condition(request.getCondition())
                .trueBlockId(request.getTrueBlockId())
                .falseBlockId(request.getFalseBlockId())
                .build();
        
        Block saved = blockRepository.save(logic);
        
        log.info("Created condition logic: {}", saved.getId());
        
        return convertToDTO(saved);
    }
    
    /**
     * Create set variable logic
     * @throws Exception 
     */
    @Transactional
    public BlockDTO createSetVariable(CreateSetVariableRequest request) throws Exception {
    	try {
//    		 verifyOwnership(request.getChatbotId());
    	        
    	        Chatbot chatbot = chatbotRepository.findById(request.getChatbotId())
    	                .orElseThrow(() -> new RuntimeException("Chatbot not found"));
    	        
    	        Block logic = Block.builder()
    	                .chatbot(chatbot)
    	                .blockType(BlockType.SET_VARIABLE)
//    	                .name(request.getName())
    	                .blockOrder(request.getBlockOrder())
    	                .variableName(request.getVariableName())
    	                .variableValue(request.getVariableValue())
    	                .trueBlockId(request.getNextBlockId())  // Next block after setting variable
    	                .build();
    	        
    	        Block saved = blockRepository.save(logic);
    	        
    	        log.info("Created set variable logic: {} = {}", 
    	                saved.getVariableName(), saved.getVariableValue());
    	        
    	        return convertToDTO(saved);
		} catch (Exception e) {
			throw new Exception(e.getMessage());
		}
       
    }
    
    /**
     * Create script logic
     */
    @Transactional
    public BlockDTO createScript(CreateScriptRequest request) {
        verifyOwnership(request.getChatbotId());
        
        Chatbot chatbot = chatbotRepository.findById(request.getChatbotId())
                .orElseThrow(() -> new RuntimeException("Chatbot not found"));
        
        // Validate script (basic check)
        try {
//            scriptEngine.eval(request.getScript());
        	validateJavaScript(request.getScript());
        } catch (Exception e) {
            throw new RuntimeException("Invalid JavaScript: " + e.getMessage());
        }
        
        Block logic = Block.builder()
                .chatbot(chatbot)
                .blockType(BlockType.SCRIPT)
//                .name(request.getName())
                .blockOrder(request.getBlockOrder())
                .condition(request.getScript())  // Store script in condition field
                .trueBlockId(request.getNextBlockId())
                .build();
        
        Block saved = blockRepository.save(logic);
        
        log.info("Created script logic: {}", saved.getId());
        
        return convertToDTO(saved);
    }
    
    private void validateJavaScript(String script) {
    	System.out.println(script+"     java scritp");
        try (Context context = Context.newBuilder("js")
                .allowAllAccess(false)  // Security: restrict access
                .option("js.strict", "true")
                .build()) {
            
            context.eval("js", script);
        }
    }
    
    /**
     * Create redirect logic
     */
    @Transactional
    public BlockDTO createRedirect(CreateRedirectRequest request) {
        verifyOwnership(request.getChatbotId());
        
        Chatbot chatbot = chatbotRepository.findById(request.getChatbotId())
                .orElseThrow(() -> new RuntimeException("Chatbot not found"));
        
        Block logic = Block.builder()
                .chatbot(chatbot)
                .blockType(BlockType.REDIRECT)
                .blockOrder(request.getBlockOrder())
                .trueBlockId(request.getTargetBlockId())
                .build();
        
        Block saved = blockRepository.save(logic);
        
        log.info("Created redirect logic to block: {}", saved.getTrueBlockId());
        
        return convertToDTO(saved);
    }
    
    /**
     * Create A/B test logic
     */
    @Transactional
    public BlockDTO createABTest(CreateABTestRequest request) {
        verifyOwnership(request.getChatbotId());
        
        Chatbot chatbot = chatbotRepository.findById(request.getChatbotId())
                .orElseThrow(() -> new RuntimeException("Chatbot not found"));
        
        Block logic =Block.builder()
                .chatbot(chatbot)
                .blockType(BlockType.AB_TEST)
//                .name(request.getName())
                .blockOrder(request.getBlockOrder())
                .trueBlockId(request.getPathABlockId())
                .falseBlockId(request.getPathBBlockId())
                .condition(String.valueOf(request.getPathAWeight()))  // Store weight
                .build();
        
        Block saved = blockRepository.save(logic);
        
        log.info("Created A/B test logic: {}% path A, {}% path B", 
                request.getPathAWeight(), 100 - request.getPathAWeight());
        
        return convertToDTO(saved);
    }
    
    /**
     * Update logic block
     */
//    @Transactional
//    public LogicBlockDTO updateLogic(Long logicId, UpdateLogicRequest request) {
//        LogicBlock logic = logicBlockRepository.findById(logicId)
//                .orElseThrow(() -> new RuntimeException("Logic block not found"));
//        
//        verifyOwnership(logic.getChatbot().getId());
//        
//        if (request.getName() != null) {
//            logic.setName(request.getName());
//        }
//        if (request.getCondition() != null) {
//            logic.setCondition(request.getCondition());
//        }
//        if (request.getTrueBlockId() != null) {
//            logic.setTrueBlockId(request.getTrueBlockId());
//        }
//        if (request.getFalseBlockId() != null) {
//            logic.setFalseBlockId(request.getFalseBlockId());
//        }
//        
//        LogicBlock updated = logicBlockRepository.save(logic);
//        
//        return convertToDTO(updated);
//    }
//    
    /**
     * Delete logic block
     */
    @Transactional
    public void deleteLogic(Long logicId) {
        Block logic = blockRepository.findById(logicId)
                .orElseThrow(() -> new RuntimeException("Logic block not found"));
        
        verifyOwnership(logic.getChatbot().getId());
        
        blockRepository.delete(logic);
        log.info("Deleted logic block: {}", logicId);
    }
    
    /**
     * Test logic block
     */
    public TestLogicResponse testLogic(Long logicId, TestLogicRequest request) {
        Block logic = blockRepository.findById(logicId)
                .orElseThrow(() -> new RuntimeException("Logic block not found"));
        
        verifyOwnership(logic.getChatbot().getId());
        
        try {
            Long nextBlockId = evaluateLogic(logic, request.getVariables());
            
            return TestLogicResponse.builder()
                    .success(true)
                    .result("Evaluation successful")
                    .nextBlockId(nextBlockId)
                    .message("Logic will route to block: " + nextBlockId)
                    .build();
                    
        } catch (Exception e) {
            return TestLogicResponse.builder()
                    .success(false)
                    .result("Evaluation failed")
                    .message(e.getMessage())
                    .build();
        }
    }
    
    /**
     * Reorder logic blocks
     */
    @Transactional
    public void reorderLogic(ReorderLogicRequest request) {
        verifyOwnership(request.getChatbotId());
        
        List<Long> logicIds = request.getLogicIds();
        
        for (int i = 0; i < logicIds.size(); i++) {
            Block logic = blockRepository.findById(logicIds.get(i))
                    .orElseThrow(() -> new RuntimeException("Logic block not found"));
            
            logic.setBlockOrder(i);
            blockRepository.save(logic);
        }
        
        log.info("Reordered {} logic blocks", logicIds.size());
    }
    
    /**
     * Evaluate logic block (used during chat execution)
     */
    public Long evaluateLogic(Block logic, Map<String, Object> variables) {
        switch (logic.getBlockType()) {
            case CONDITION:
                return evaluateCondition(logic, variables);
            
            case AB_TEST:
                return evaluateABTest(logic);
            
            case REDIRECT:
                return logic.getTrueBlockId();
            
            case SET_VARIABLE:
                // Variable is set in chat session
                return logic.getTrueBlockId();
            
            case SCRIPT:
                return executeScript(logic, variables);
            
            default:
                return logic.getTrueBlockId();
        }
    }
    
    
    private Long evaluateABTest(Block logic) {
        int weight = Integer.parseInt(logic.getCondition());  // Weight for path A
        int randomValue = random.nextInt(100);
        
        return randomValue < weight ? logic.getTrueBlockId() : logic.getFalseBlockId();
    }
    
//    private Long executeScript(LogicBlock logic, Map<String, Object> variables) {
//        try {
//            // Set variables in script context
//            for (Map.Entry<String, Object> entry : variables.entrySet()) {
//                scriptEngine.put(entry.getKey(), entry.getValue());
//            }
//            
//            // Execute script
//            scriptEngine.eval(logic.getCondition());
//            
//            return logic.getTrueBlockId();
//            
//        } catch (Exception e) {
//            log.error("Failed to execute script: {}", e.getMessage());
//            return logic.getTrueBlockId();
//        }
//    }
    
    // Helper methods
    
    private void verifyOwnership(Long chatbotId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email);
        
        Chatbot chatbot = chatbotRepository.findById(chatbotId)
                .orElseThrow(() -> new RuntimeException("Chatbot not found"));
        
        if (!chatbot.getCreator().getId().equals(user.getId())) {
            throw new RuntimeException("Access denied");
        }
    }
    
    private BlockDTO convertToDTO(Block logic) {
        return BlockDTO.builder()
                .id(logic.getId())
                .chatbotId(logic.getChatbot().getId())
                .blockType(logic.getBlockType())
                .blockOrder(logic.getBlockOrder())
                .name(logic.getName())
                .condition(logic.getCondition())
                .configuration(logic.getConfiguration())
                .trueBlockId(logic.getTrueBlockId())
                .falseBlockId(logic.getFalseBlockId())
                .variableName(logic.getVariableName())
                .variableValue(logic.getVariableValue())
                .createdAt(logic.getCreatedAt())
                .build();
    }
    
    
    private Long executeScript(Block logic, Map<String, Object> variables) {
        try (Context context = Context.newBuilder("js")
                .allowAllAccess(false)
                .option("js.strict", "true")
                .build()) {
            
            // Set variables in context
            for (Map.Entry<String, Object> entry : variables.entrySet()) {
                context.getBindings("js").putMember(entry.getKey(), entry.getValue());
            }
            
            // Execute script
            Value result = context.eval("js", logic.getCondition());
            
            log.info("Script executed successfully. Result: {}", result);
            
            return logic.getTrueBlockId();
            
        } catch (Exception e) {
            log.error("Failed to execute script: {}", e.getMessage());
            return logic.getTrueBlockId();
        }
    }
    
    private Long evaluateCondition(Block logic, Map<String, Object> variables) {
        try (Context context = Context.newBuilder("js")
                .allowAllAccess(false)
                .option("js.strict", "true")
                .build()) {
            
            // Replace variables in condition
            String condition = logic.getCondition();
            
            for (Map.Entry<String, Object> entry : variables.entrySet()) {
                String placeholder = "{{" + entry.getKey() + "}}";
                String value = entry.getValue() instanceof String 
                    ? "'" + entry.getValue() + "'" 
                    : String.valueOf(entry.getValue());
                condition = condition.replace(placeholder, value);
            }
            
            log.info("Evaluating condition: {}", condition);
            
            // Evaluate
            Value result = context.eval("js", condition);
            boolean isTrue = result.asBoolean();
            
            log.info("Condition result: {}", isTrue);
            
            return isTrue ? logic.getTrueBlockId() : logic.getFalseBlockId();
            
        } catch (Exception e) {
            log.error("Failed to evaluate condition: {}", e.getMessage());
            return logic.getFalseBlockId();
        }
    }
}