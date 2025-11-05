package com.typebot.service;

import com.typebot.model.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.typebot.dto.*;
import com.typebot.repository.*;
import lombok.extern.slf4j.Slf4j;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.ResourceAccessException;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
public class BlockService {


	
	private BlockDTO convertToDTO(Block block) {
	    return BlockDTO.builder()
	        .id(block.getId())
	        .blockOrder(block.getBlockOrder())
	        .blockType(block.getBlockType())
	        .content(block.getContent())
	        .chatbotId(block.getChatbot() != null ? block.getChatbot().getId() : null)
	        .nextBlockId(block.getNextBlockId())
	        .name(block.getName())
	        .condition(block.getCondition())
	        .configuration(block.getConfiguration())
	        .trueBlockId(block.getTrueBlockId())
	        .falseBlockId(block.getFalseBlockId())
	        .variableName(block.getVariableName())
	        .variableValue(block.getVariableValue())
	        .createdAt(block.getCreatedAt())
	        .build();
	}

	


    
    
    @Autowired
    private BlockRepository blockRepository;

    @Autowired
    private ChatbotRepository chatbotRepository;
    
    @Autowired
    private ObjectMapper objectMapper;

    /**
     * Get all blocks for a chatbot
     * @throws Exception 
     */
    public List<BlockDTO> getBlocksByChatbot(Long chatbotId) throws Exception {
    	try {
    		Chatbot chatbot = chatbotRepository.findById(chatbotId)
    	            .orElseThrow(() -> new RuntimeException("Chatbot not found"));

    	        return blockRepository.findByChatbot(chatbot).stream()
    	            .sorted(Comparator.comparingInt(Block::getBlockOrder))
    	            .map(this::convertToDTO)
    	            .collect(Collectors.toList());
		} catch (Exception e) {
			throw new Exception(e.getMessage());
		}
        
    }

    /**
     * Create new block
     * @throws Exception 
     */
    public BlockDTO createBlock(CreateBlockRequest request) throws Exception {
    	try {
    		System.out.println(request.getChatbotId()+"    chatBotId");
            Chatbot chatbot = chatbotRepository.findById(request.getChatbotId())
                .orElseThrow(() -> new RuntimeException("Chatbot not found"));
            
            List<Block> existingBlocks = blockRepository
                    .findByChatbotIdOrderByBlockOrder(request.getChatbotId());
            
            String response=null;
             switch(request.getBlockType()) {
             case TEXT:
             case  SCRIPT:
             case QUESTION:
             case SET_VARIABLE:
             case CONDITION:
             case CHOICE:
            	response=request.getContent();
            	break;
             case IMAGE:
             case VIDEO:
             case GIF:
            	 response=request.getContent();
            	 break;
            	 default:
            	 throw new Exception("unsupported Block content");
             }

            Block block = Block.builder()
                .chatbot(chatbot)
                .blockOrder(request.getBlockOrder())
                .blockType(request.getBlockType())
                .content(request.getContent())
                .nextBlockId(request.getNextBlockId())
                .blockOrder(request.getBlockOrder())
    	        .blockType(request.getBlockType())
    	        .content(request.getContent())
    	        .nextBlockId(request.getNextBlockId())
    	        .name(request.getName())
    	        .condition(request.getCondition())
    	        .configuration(request.getConfiguration())
    	        .trueBlockId(request.getTrueBlockId())
    	        .falseBlockId(request.getFalseBlockId())
    	        .variableName(request.getVariableName())
    	        .variableValue(request.getVariableValue())
                .build();

            Block saved = blockRepository.save(block);
            log.info("Created new block with ID: {}", saved.getId());
            if (request.getBlockOrder() > 0) {
                Block previousBlock = findPreviousBlock(existingBlocks, request.getBlockOrder());
                
                if (previousBlock != null) {
                    previousBlock.setNextBlockId(saved.getId());
                    blockRepository.save(previousBlock);
                    log.info("Auto-connected Block {} → Block {}", 
                            previousBlock.getId(), saved.getId());
                }
            }
            
            log.info("Created new block with ID: {}", saved.getId());
            
            return convertToDTO(saved);
		} catch (Exception e) {
			throw new Exception(e.getMessage());
		}
    }
    	
    private Block findPreviousBlock(List<Block> blocks, Integer currentOrder) {
        return blocks.stream()
                .filter(b -> b.getBlockOrder() < currentOrder)
                .max(Comparator.comparing(Block::getBlockOrder))
                .orElse(null);
    }


    /**
     * Update block
     */
    public BlockDTO updateBlock(Long id, UpdateBlockRequest request) {
        Block block = blockRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Block not found"));

        if (request.getBlockType() != null) block.setBlockType(request.getBlockType());
        if (request.getContent() != null) block.setContent(request.getContent());
        if (request.getNextBlockId() != 0) block.setNextBlockId(request.getNextBlockId());

        Block updated = blockRepository.save(block);
        log.info("Updated block with ID: {}", id);
        
        return convertToDTO(updated);
    }

    /**
     * Delete block
     */
    public BlockDTO deleteBlock(Long id) {
        Block block = blockRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Block not found"));
        
        blockRepository.delete(block);
        log.info("Deleted block with ID: {}", id);
		return null;
    }

    /**
     * Reorder blocks
     */
    public void reorderBlocks(ReorderBlocksRequest request) {
        request.getBlockOrders().forEach((blockId, order) -> {
            Block block = blockRepository.findById(blockId)
                .orElseThrow(() -> new RuntimeException("Block not found"));
            block.setBlockOrder(order);
            blockRepository.save(block);
        });
        
        log.info("Reordered blocks for chatbot ID: {}", request.getChatbotId());
    }

    @Transactional
    public void updateNextBlockId(Long blockId, Long nextBlockId) {
        log.info("Updating block {} with nextBlockId: {}", blockId, nextBlockId);

        Block block = blockRepository.findById(blockId)
                .orElseThrow(() -> new ResourceAccessException("Block not found with id: " + blockId));

        block.setNextBlockId(nextBlockId); 
        blockRepository.save(block);

        log.info("Successfully updated block {} with nextBlockId: {}", blockId, nextBlockId);
    }

//	public Block createBulkBlockFromJSON(BulkBlockRequest request) throws Exception {
//        
//        // Get chatbot
//        Chatbot chatbot = chatbotRepository.findById(request.getChatbotId())
//                .orElseThrow(() -> new RuntimeException("Chatbot not found"));
//        
//        // Create children list with proper ordering
//        List<Map<String, Object>> children = new ArrayList<>();
//        int order = 0;
//        
//        for (BulkStep step : request.getSteps()) {
//            Map<String, Object> child = new LinkedHashMap<>();
//            
//            if ("question".equals(step.getType())) {
//                // Add question
//                child.put("fileName", null);
//                child.put("type", "question");
//                child.put("content", step.getContent());
//                child.put("url", null);
//                child.put("order", order++);
//                children.add(child);
//                
//                // Add corresponding variable if provided
//                if (step.getVariableName() != null) {
//                    Map<String, Object> varChild = new LinkedHashMap<>();
//                    varChild.put("fileName", null);
//                    varChild.put("type", "variable");
//                    varChild.put("content", step.getVariableName() + "={{input}}");
//                    varChild.put("url", null);
//                    varChild.put("order", order++);
//                    children.add(varChild);
//                }
//                
//            } else if ("text".equals(step.getType())) {
//                child.put("fileName", null);
//                child.put("type", "text");
//                child.put("content", step.getContent());
//                child.put("url", null);
//                child.put("order", order++);
//                children.add(child);
//                
//            } else if ("image".equals(step.getType()) || 
//                       "video".equals(step.getType()) || 
//                       "gif".equals(step.getType())) {
//                child.put("fileName", step.getFileName());
//                child.put("type", step.getType());
//                child.put("content", null);
//                child.put("url", step.getUrl());
//                child.put("order", order++);
//                children.add(child);
//            }
//        }
//        
//        // Convert to JSON string
//        String jsonContent = objectMapper.writeValueAsString(children);
//        
//        // Create block
//        Block block = Block.builder()
//                .chatbot(chatbot)
//                .blockType(request.getBlockType())
//                .blockOrder(request.getBlockOrder())
//                .content(jsonContent)
//                .nextBlockId(0L)
//                .build();
//        
//        block = blockRepository.save(block);
//        
//        // Handle previous block linking
//        if (request.getPreviousBlockId() != null) {
//            updateNextBlockId(request.getPreviousBlockId(), block.getId());
//            log.info("🔗 Linked previous block {} → new block {}", 
//                    request.getPreviousBlockId(), block.getId());
//        } else {
//            Optional<Block> lastBlockOpt = blockRepository
//                    .findTopByChatbotIdOrderByIdDesc(request.getChatbotId());
//            
//            if (lastBlockOpt.isPresent()) {
//                Block lastBlock = lastBlockOpt.get();
//                if (!lastBlock.getId().equals(block.getId())) {
//                    updateNextBlockId(lastBlock.getId(), block.getId());
//                    log.info("🤖 Auto-linked last block {} → new block {}", 
//                            lastBlock.getId(), block.getId());
//                }
//            }
//        }
//        
//        return block;
//    }
    
    
// public Block createBulkBlockFromJSON(BulkBlockRequest request) throws Exception {
//        
//        // Get chatbot
//        Chatbot chatbot = chatbotRepository.findById(request.getChatbotId())
//                .orElseThrow(() -> new RuntimeException("Chatbot not found"));
//        
//        // Create children list with proper ordering
//        List<Map<String, Object>> children = new ArrayList<>();
//        int order = 0;
//        
//        for (BulkStep step : request.getSteps()) {
//            Map<String, Object> child = new LinkedHashMap<>();
//            
//            if ("question".equals(step.getType())) {
//                // Add question
//                child.put("fileName", null);
//                child.put("type", "question");
//                child.put("content", step.getContent());
//                child.put("url", null);
//                child.put("order", order++);
//                children.add(child);
//                
//                // Add corresponding variable if provided
//                if (step.getVariableName() != null) {
//                    Map<String, Object> varChild = new LinkedHashMap<>();
//                    varChild.put("fileName", null);
//                    varChild.put("type", "variable");
//                    varChild.put("content", step.getVariableName() + "={{input}}");
//                    varChild.put("url", null);
//                    varChild.put("order", order++);
//                    children.add(varChild);
//                }
//                
//            } else if ("text".equals(step.getType())) {
//                child.put("fileName", null);
//                child.put("type", "text");
//                child.put("content", step.getContent());
//                child.put("url", null);
//                child.put("order", order++);
//                children.add(child);
//                
//            } else if ("image".equals(step.getType()) || 
//                       "video".equals(step.getType()) || 
//                       "gif".equals(step.getType())) {
//                child.put("fileName", step.getFileName());
//                child.put("type", step.getType());
//                child.put("content", null);
//                child.put("url", step.getUrl());
//                child.put("order", order++);
//                children.add(child);
//            }
//        }
//        
//        // Convert to JSON string
//        String jsonContent = objectMapper.writeValueAsString(children);
//        
//        // Create block
//        Block block = Block.builder()
//                .chatbot(chatbot)
//                .blockType(request.getBlockType())
//                .blockOrder(request.getBlockOrder())
//                .content(request.getContent())
//                .content(jsonContent)
//                .nextBlockId(0L)
//                .build();
//        
//        block = blockRepository.save(block);
//        
//        // Handle previous block linking
//        if (request.getPreviousBlockId() != null) {
//            updateNextBlockId(request.getPreviousBlockId(), block.getId());
//            log.info("🔗 Linked previous block {} → new block {}", 
//                    request.getPreviousBlockId(), block.getId());
//        } else {
//            Optional<Block> lastBlockOpt = blockRepository
//                    .findTopByChatbotIdOrderByIdDesc(request.getChatbotId());
//            
//            if (lastBlockOpt.isPresent()) {
//                Block lastBlock = lastBlockOpt.get();
//                if (!lastBlock.getId().equals(block.getId())) {
//                    updateNextBlockId(lastBlock.getId(), block.getId());
//                    log.info("🤖 Auto-linked last block {} → new block {}", 
//                            lastBlock.getId(), block.getId());
//                }
//            }
//        }
//        
//        return block;
//    }
    
    
//public Block createBulkBlockFromJSON(BulkBlockRequest request) throws Exception {
//        
//        // Get chatbot
//        Chatbot chatbot = chatbotRepository.findById(request.getChatbotId())
//                .orElseThrow(() -> new RuntimeException("Chatbot not found"));
//        
//        // Create children list with proper ordering
//        List<Map<String, Object>> children = new ArrayList<>();
//        int order = 0;
//        
//        for (BulkStep step : request.getSteps()) {
//            Map<String, Object> child = new LinkedHashMap<>();
//            
//            if ("question".equals(step.getType())) {
//                // Add question
//                child.put("fileName", null);
//                child.put("type", "question");
//                child.put("content", step.getContent());
//                child.put("url", null);
//                child.put("order", order++);
//                children.add(child);
//                
//                // Add corresponding variable if provided
//                if (step.getVariableName() != null) {
//                    Map<String, Object> varChild = new LinkedHashMap<>();
//                    varChild.put("fileName", null);
//                    varChild.put("type", "variable");
//                    varChild.put("content", step.getVariableName() + "={{input}}");
//                    varChild.put("url", null);
//                    varChild.put("order", order++);
//                    children.add(varChild);
//                }
//                
//            } else if ("text".equals(step.getType())) {
//                child.put("fileName", null);
//                child.put("type", "text");
//                child.put("content", step.getContent());
//                child.put("url", null);
//                child.put("order", order++);
//                children.add(child);
//                
//            } else if ("image".equals(step.getType()) || 
//                       "video".equals(step.getType()) || 
//                       "gif".equals(step.getType())) {
//                child.put("fileName", step.getFileName());
//                child.put("type", step.getType());
//                child.put("content", null);
//                child.put("url", step.getUrl());
//                child.put("order", order++);
//                children.add(child);
//            }
//        }
//        
//        // Convert to JSON string
//        String jsonContent = objectMapper.writeValueAsString(children);
//        
//        // Create block
//        Block block = Block.builder()
//                .chatbot(chatbot)
//                .blockType(request.getBlockType())
//                .blockOrder(request.getBlockOrder())
//                .name(request.getContent())  // ✅ Save content in name field
//                .content(jsonContent)        // Save children JSON in content field
//                .nextBlockId(0L)
//                .build();
//        
//        block = blockRepository.save(block);
//        
//        // Handle previous block linking
//        if (request.getPreviousBlockId() != null) {
//            updateNextBlockId(request.getPreviousBlockId(), block.getId());
//            log.info("🔗 Linked previous block {} → new block {}", 
//                    request.getPreviousBlockId(), block.getId());
//        } else {
//            Optional<Block> lastBlockOpt = blockRepository
//                    .findTopByChatbotIdOrderByIdDesc(request.getChatbotId());
//            
//            if (lastBlockOpt.isPresent()) {
//                Block lastBlock = lastBlockOpt.get();
//                if (!lastBlock.getId().equals(block.getId())) {
//                    updateNextBlockId(lastBlock.getId(), block.getId());
//                    log.info("🤖 Auto-linked last block {} → new block {}", 
//                            lastBlock.getId(), block.getId());
//                }
//            }
//        }
//        
//        return block;
//    }
    
public Block createBulkBlockFromJSON(BulkBlockRequest request) throws Exception {
        
        log.info("📝 Creating block with content: {}", request.getContent());
        
        // Get chatbot
        Chatbot chatbot = chatbotRepository.findById(request.getChatbotId())
                .orElseThrow(() -> new RuntimeException("Chatbot not found"));
        
        // Create children list with proper ordering
        List<Map<String, Object>> children = new ArrayList<>();
        int order = 0;
        
        for (BulkStep step : request.getSteps()) {
            Map<String, Object> child = new LinkedHashMap<>();
            
            if ("question".equals(step.getType())) {
                // Add question
                child.put("fileName", null);
                child.put("type", "question");
                child.put("content", step.getContent());
                child.put("url", null);
                child.put("order", order++);
                children.add(child);
                
                // Add corresponding variable if provided
                if (step.getVariableName() != null) {
                    Map<String, Object> varChild = new LinkedHashMap<>();
                    varChild.put("fileName", null);
                    varChild.put("type", "variable");
                    varChild.put("content", step.getVariableName() + "={{input}}");
                    varChild.put("url", null);
                    varChild.put("order", order++);
                    children.add(varChild);
                }
                
            } else if ("text".equals(step.getType())) {
                child.put("fileName", null);
                child.put("type", "text");
                child.put("content", step.getContent());
                child.put("url", null);
                child.put("order", order++);
                children.add(child);
                
            } else if ("image".equals(step.getType()) || 
                       "video".equals(step.getType()) || 
                       "gif".equals(step.getType())) {
                child.put("fileName", step.getFileName());
                child.put("type", step.getType());
                child.put("content", null);
                child.put("url", step.getUrl());
                child.put("order", order++);
                children.add(child);
            }
        }
        
        // Convert to JSON string
        String jsonContent = objectMapper.writeValueAsString(children);
        
        // Create block
        Block block = Block.builder()
                .chatbot(chatbot)
                .blockType(request.getBlockType())
                .blockOrder(request.getBlockOrder())
                .name(request.getContent())  // ✅ Save content in name field
                .content(jsonContent)        // Save children JSON in content field
                .nextBlockId(0L)
                .build();
        
        log.info("💾 Saving block with name: {}, blockType: {}", block.getName(), block.getBlockType());
        
        block = blockRepository.save(block);
        
        log.info("✅ Block saved with ID: {}, name: {}", block.getId(), block.getName());
        
        // Handle previous block linking
        if (request.getPreviousBlockId() != null) {
            updateNextBlockId(request.getPreviousBlockId(), block.getId());
            log.info("🔗 Linked previous block {} → new block {}", 
                    request.getPreviousBlockId(), block.getId());
        } else {
            Optional<Block> lastBlockOpt = blockRepository
                    .findTopByChatbotIdOrderByIdDesc(request.getChatbotId());
            
            if (lastBlockOpt.isPresent()) {
                Block lastBlock = lastBlockOpt.get();
                if (!lastBlock.getId().equals(block.getId())) {
                    updateNextBlockId(lastBlock.getId(), block.getId());
                    log.info("🤖 Auto-linked last block {} → new block {}", 
                            lastBlock.getId(), block.getId());
                }
            }
        }
        
        return block;
    }
    
//    private void updateNextBlockId(Long blockId, Long nextBlockId) {
//        Block block = blockRepository.findById(blockId)
//                .orElseThrow(() -> new RuntimeException("Block not found"));
//        block.setNextBlockId(nextBlockId);
//        blockRepository.save(block);
//    }

//    private void updateNextBlockId(Long blockId, Long nextBlockId) {
//        Block block = blockRepository.findById(blockId)
//                .orElseThrow(() -> new RuntimeException("Block not found"));
//        block.setNextBlockId(nextBlockId);
//        blockRepository.save(block);
//    }


}
