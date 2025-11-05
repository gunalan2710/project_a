package com.typebot.controller;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.typebot.ApiResponse.ApiResponse;
import com.typebot.ApiResponse.ApiResponseTemplete;
import com.typebot.Enum.BlockType;
import com.typebot.dto.BlockDTO;
import com.typebot.dto.BulkBlockRequest;
import com.typebot.dto.BulkStep;
import com.typebot.dto.CreateBlockRequest;
import com.typebot.dto.MultiBulkBlockRequest;
import com.typebot.dto.ReorderBlocksRequest;
import com.typebot.dto.SingleBlockRequest;
import com.typebot.dto.UpdateBlockRequest;
import com.typebot.model.Block;
import com.typebot.repository.BlockRepository;
import com.typebot.service.BlockService;
import com.typebot.service.FileStorageService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/v1/blocks")
@CrossOrigin(origins = "*")
public class BlockController {


    @Autowired
    private BlockService blockService;
    @Autowired
    FileStorageService fileStorageService;
    
    @Autowired
    private BlockRepository blockRepository;
    @Autowired
    ApiResponseTemplete apires;

    /**
     * Get all blocks for a chatbot
     */
    @GetMapping("/chatbot/{chatbotId}")
    public ResponseEntity<ApiResponse> getBlocksByChatbot(@PathVariable Long chatbotId) {
    	try {
    		 log.info("Fetching blocks for chatbot ID: {}", chatbotId);
    		 List<BlockDTO>blockDTOs=blockService.getBlocksByChatbot(chatbotId);
    	        return apires.apires(blockDTOs, 200, true);
		} catch (Exception e) {
			return  apires.apiresponse(null,404,false,e.getMessage());
		}
       
    }

    /**
     * Create new block
     * @throws Exception 
     */
//    @PostMapping
//    @PreAuthorize("isAuthenticated()")
//    public ResponseEntity<BlockDTO> createBlock(@Valid @RequestBody CreateBlockRequest request) throws Exception {
//        log.info("Creating new block for chatbot ID: {}", request.getChatbotId());
//        return ResponseEntity.ok(blockService.createBlock(request));
//    }
    
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> createBlock(@Valid @RequestBody CreateBlockRequest request) throws Exception {
    	try {
    		log.info("Creating new block for chatbot ID: {}", request.getChatbotId());
    		BlockDTO blockDTO=blockService.createBlock(request);   		
    		return apires.apires(blockDTO, 200, true);
		} catch (Exception e) {
			return apires.apiresponse(null, 404, false, e.getMessage());
		}
       
//        return ResponseEntity.ok(blockService.createBlock(request));
    }

    /**
     * Update block
     */
    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> updateBlock(
            @PathVariable Long id,
            @Valid @RequestBody UpdateBlockRequest request) {
    	try {
    		 log.info("Updating block with ID: {}", id);
    		 BlockDTO dto=blockService.updateBlock(id, request);
    		 return apires.apires(dto, 200, true);
		} catch (Exception e) {
			return apires.apiresponse(null, 404, false, e.getMessage());
		}
       
    }

    /**
     * Delete block
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse> deleteBlock(@PathVariable Long id) {
    	try {
    		 log.info("Deleting block with ID: {}", id);
    		 BlockDTO dto= blockService.deleteBlock(id);
    		 return apires.apires(dto, 200, true);
		} catch (Exception e) {
			return apires.apiresponse(null, 404, false, e.getMessage());
		}
       
    }
    
//    @PostMapping("/bulk-upload")
//    @PreAuthorize("isAuthenticated()")
//    public ResponseEntity<BlockDTO> createBlockWithBulkContent(
//            @RequestPart(value = "images", required = false) List<MultipartFile> images,
//            @RequestPart(value = "videos", required = false) List<MultipartFile> videos,
//            @RequestPart(value = "gifs", required = false) List<MultipartFile> gifs,
//            @RequestParam(value = "texts", required = false) List<String> texts,
//            @RequestParam("chatbotId") Long chatbotId,
//            @RequestParam("blockType") String blockType,
//            @RequestParam("blockOrder") Integer blockOrder) throws Exception {
//
//        log.info("Bulk upload: {} texts, {} images, {} videos, {} gifs", 
//                 texts != null ? texts.size() : 0,
//                 images != null ? images.size() : 0,
//                 videos != null ? videos.size() : 0,
//                 gifs != null ? gifs.size() : 0);
//
//        Map<String, Object> contentMap = new HashMap<>();
//        
//        // Add all texts
//        if (texts != null && !texts.isEmpty()) {
//            contentMap.put("texts", texts);
//        }
//        
//        // Upload all images
//        if (images != null && !images.isEmpty()) {
//            List<String> imageUrls = new ArrayList<>();
//            for (int i = 0; i < images.size(); i++) {
//                validateFileType(images.get(i), "IMAGE");
//                imageUrls.add(fileStorageService.storeFile(images.get(i), chatbotId, "IMAGE"));
//                if ((i + 1) % 50 == 0) log.info("Progress: {}/{} images", i + 1, images.size());
//            }
//            contentMap.put("images", imageUrls);
//        }
//        
//        // Upload all videos
//        if (videos != null && !videos.isEmpty()) {
//            List<String> videoUrls = new ArrayList<>();
//            for (int i = 0; i < videos.size(); i++) {
//                validateFileType(videos.get(i), "VIDEO");
//                videoUrls.add(fileStorageService.storeFile(videos.get(i), chatbotId, "VIDEO"));
//                log.info("Progress: {}/{} videos", i + 1, videos.size());
//            }
//            contentMap.put("videos", videoUrls);
//        }
//        
//        // Upload all GIFs
//        if (gifs != null && !gifs.isEmpty()) {
//            List<String> gifUrls = new ArrayList<>();
//            for (MultipartFile gif : gifs) {
//                validateFileType(gif, "GIF");
//                gifUrls.add(fileStorageService.storeFile(gif, chatbotId, "GIF"));
//            }
//            contentMap.put("gifs", gifUrls);
//        }
//
//        // Convert to JSON and save
//        String contentJson = new ObjectMapper().writeValueAsString(contentMap);
//
//        CreateBlockRequest request = CreateBlockRequest.builder()
//                .chatbotId(chatbotId)
//                .blockType(blockType)
//                .blockOrder(blockOrder)
//                .content(contentJson)
//                .build();
//
//        System.out.println("✅ Bulk upload complete!");
//        return ResponseEntity.ok(blockService.createBlock(request));
//    }

    /**
     * Reorder blocks
     */
    @PostMapping("/reorder")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> reorderBlocks(@RequestBody ReorderBlocksRequest request) {
        log.info("Reordering blocks for chatbot ID: {}", request.getChatbotId());
        blockService.reorderBlocks(request);
        return ResponseEntity.ok().build();
    }
    
    
//    @PostMapping("/bulk-upload")
//    @PreAuthorize("isAuthenticated()")
//    public ResponseEntity<Map<String, Object>> createBlockWithBulkContent(
//            @RequestPart(value = "images", required = false) List<MultipartFile> images,
//            @RequestPart(value = "videos", required = false) List<MultipartFile> videos,
//            @RequestPart(value = "gifs", required = false) List<MultipartFile> gifs,
//            @RequestParam(value = "texts", required = false) List<String> texts,
//            @RequestParam("chatbotId") Long chatbotId,
//            @RequestParam("blockType") BlockType blockType,
//            @RequestParam("blockOrder") Integer blockOrder,
//            @RequestParam(value = "previousBlockId", required = false) Long previousBlockId) throws Exception {
//
//        log.info("Bulk upload: {} texts, {} images, {} videos, {} gifs",
//                texts != null ? texts.size() : 0,
//                images != null ? images.size() : 0,
//                videos != null ? videos.size() : 0,
//                gifs != null ? gifs.size() : 0);
//
//        // Prepare content map for database storage
//        Map<String, Object> contentMap = new HashMap<>();
//        List<Map<String, Object>> children = new ArrayList<>();
//        int order = 0;
//
//        // Process texts
//        if (texts != null && !texts.isEmpty()) {
//            contentMap.put("texts", texts);
//            for (String text : texts) {
//                children.add(createChild("text", text, null, null, order++));
//            }
//        }
//
//        // Process images
//        if (images != null && !images.isEmpty()) {
//            List<String> imageUrls = uploadFiles(images, chatbotId, "IMAGE");
//            contentMap.put("images", imageUrls);
//            for (String imageUrl : imageUrls) {
//                children.add(createChild("image", null, imageUrl, extractFileName(imageUrl), order++));
//            }
//        }
//
//        // Process videos
//        if (videos != null && !videos.isEmpty()) {
//            List<String> videoUrls = uploadFiles(videos, chatbotId, "VIDEO");
//            contentMap.put("videos", videoUrls);
//            for (String videoUrl : videoUrls) {
//                children.add(createChild("video", null, videoUrl, extractFileName(videoUrl), order++));
//            }
//        }
//
//        // Process GIFs
//        if (gifs != null && !gifs.isEmpty()) {
//            List<String> gifUrls = uploadFiles(gifs, chatbotId, "GIF");
//            contentMap.put("gifs", gifUrls);
//            for (String gifUrl : gifUrls) {
//                children.add(createChild("gif", null, gifUrl, extractFileName(gifUrl), order++));
//            }
//        }
//
//        // Create block in database
//        String contentJson = new ObjectMapper().writeValueAsString(contentMap);
//        CreateBlockRequest request = CreateBlockRequest.builder()
//                .chatbotId(chatbotId)
//                .blockType(blockType)
//                .blockOrder(blockOrder)
//                .content(contentJson)
//                .build();
//
//        BlockDTO newBlock = blockService.createBlock(request);
//
//        // Link to previous block if provided
////        if (previousBlockId != null) {
////            blockService.updateNextBlockId(previousBlockId, newBlock.getId());
////        }
//
//        // Build response structure
//        Map<String, Object> response = new LinkedHashMap<>();
//        response.put("parent", List.of(buildParentData(newBlock, children)));
//
//        log.info("✅ Bulk upload complete! New block ID: {}", newBlock.getId());
//        return ResponseEntity.ok(response);
//    }
//
//    /**
//     * Upload multiple files and return their URLs
//     */
//    private List<String> uploadFiles(List<MultipartFile> files, Long chatbotId, String fileType) {
//        List<String> urls = new ArrayList<>();
//        for (int i = 0; i < files.size(); i++) {
//            validateFileType(files.get(i), fileType);
//            String url = fileStorageService.storeFile(files.get(i), chatbotId, fileType);
//            urls.add(url);
//            
//            // Log progress for images
//            if ("IMAGE".equals(fileType) && (i + 1) % 50 == 0) {
//                log.info("Progress: {}/{} images uploaded", i + 1, files.size());
//            }
//        }
//        return urls;
//    }
//
//    /**
//     * Create a child object
//     */
//    private Map<String, Object> createChild(String type, String content, String url, String fileName, int order) {
//        Map<String, Object> child = new LinkedHashMap<>();
//        child.put("fileName", fileName);
//        child.put("type", type);
//        child.put("content", content);
//        child.put("url", url);
//        child.put("order", order);
//        return child;
//    }
//
//    /**
//     * Build parent data structure
//     */
//    private Map<String, Object> buildParentData(BlockDTO block, List<Map<String, Object>> children) {
//        Map<String, Object> parentData = new LinkedHashMap<>();
//        parentData.put("chatbotId", block.getChatbotId());
//        parentData.put("blockType", block.getBlockType());
//        parentData.put("id", block.getId());
//        parentData.put("blockOrder", block.getBlockOrder());
//        parentData.put("children", children);
//        
//        // Build connections
//        Map<String, Object> connection = new LinkedHashMap<>();
//        connection.put("createdAt", new SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy").format(new Date()));
//        connection.put("nextBlockId", block.getNextBlockId());
//        connection.put("totalChildren", children.size());
//        
//        parentData.put("connections", List.of(connection));
//        
//        return parentData;
//    }
// 
//
//    /**
//     * Extract filename from URL
//     */
//    private String extractFileName(String url) {
//        if (url == null) return null;
//        int lastSlash = url.lastIndexOf('/');
//        return lastSlash != -1 ? url.substring(lastSlash + 1) : url;
//    }
//    
//    
//    private void validateFileType(MultipartFile file, String blockType) {
//        String contentType = file.getContentType();
//
//        switch (blockType.toUpperCase()) {
//            case "IMAGE":
//                if (contentType == null || !contentType.startsWith("image/")) {
//                    throw new IllegalArgumentException("Invalid file type. Expected image file.");
//                }
//                break;
//            case "VIDEO":
//                if (contentType == null || !contentType.startsWith("video/")) {
//                    throw new IllegalArgumentException("Invalid file type. Expected video file.");
//                }
//                break;
//            case "GIF":
//                if (!"image/gif".equals(contentType)) {
////                    throw new IllegalArgumentException("Invalid file type. Expected GIF file.");
//                	System.out.println("Invalid file type. Expected GIF file");
//                }
//                break;
//            default:
//                throw new IllegalArgumentException("Block type does not support file upload: " + blockType);
//        }
//    }
    
    
//    @PostMapping("/bulk-upload")
//    @PreAuthorize("isAuthenticated()")
//    public ResponseEntity<Map<String, Object>> createBlockWithBulkContent(
//            @RequestPart(value = "images", required = false) List<MultipartFile> images,
//            @RequestPart(value = "videos", required = false) List<MultipartFile> videos,
//            @RequestPart(value = "gifs", required = false) List<MultipartFile> gifs,
//            @RequestParam(value = "texts", required = false) List<String> texts,
//            @RequestParam(value = "questions", required = false) List<String> questions,  // NEW
//            @RequestParam(value = "variableNames", required = false) List<String> variableNames,  // NEW
//            @RequestParam(value = "variableValues", required = false) List<String> variableValues,  // NEW
//            @RequestParam("chatbotId") Long chatbotId,
//            @RequestParam("blockType") BlockType blockType,
//            @RequestParam("blockOrder") Integer blockOrder,
//            @RequestParam(value = "previousBlockId", required = false) Long previousBlockId) throws Exception {
//
//        log.info("Bulk upload: {} texts, {} images, {} videos, {} gifs, {} questions, {} variables",
//                texts != null ? texts.size() : 0,
//                images != null ? images.size() : 0,
//                videos != null ? videos.size() : 0,
//                gifs != null ? gifs.size() : 0,
//                questions != null ? questions.size() : 0,
//                variableNames != null ? variableNames.size() : 0);
//
//        List<BlockDTO> createdBlocks = new ArrayList<>();
//        Long lastBlockId = previousBlockId;
//        int currentOrder = blockOrder;
//
//        // Process texts
//        if (texts != null && !texts.isEmpty()) {
//            for (String text : texts) {
//                BlockDTO textBlock = createTextBlock(chatbotId, text, currentOrder++, lastBlockId);
//                createdBlocks.add(textBlock);
//                lastBlockId = textBlock.getId();
//            }
//        }
//
//        // Process questions (INPUT blocks)
//        if (questions != null && !questions.isEmpty()) {
//            for (int i = 0; i < questions.size(); i++) {
//                String question = questions.get(i);
//                
//                // Create QUESTION block
//                BlockDTO questionBlock = createQuestionBlock(chatbotId, question, currentOrder++, lastBlockId);
//                createdBlocks.add(questionBlock);
//                lastBlockId = questionBlock.getId();
//                
//                // Create corresponding SET_VARIABLE logic block
//                if (variableNames != null && i < variableNames.size()) {
//                    String varName = variableNames.get(i);
//                    String varValue = (variableValues != null && i < variableValues.size()) 
//                        ? variableValues.get(i) 
//                        : "{{input}}";
//                    
//                    BlockDTO logicBlock = createSetVariableBlock(
//                        chatbotId, varName, varValue, currentOrder++, lastBlockId);
//                    createdBlocks.add(logicBlock);
//                    lastBlockId = logicBlock.getId();
//                }
//            }
//        }
//
//        // Process images
//        if (images != null && !images.isEmpty()) {
//            List<String> imageUrls = uploadFiles(images, chatbotId, "IMAGE");
//            for (String imageUrl : imageUrls) {
//                BlockDTO imageBlock = createImageBlock(chatbotId, imageUrl, currentOrder++, lastBlockId);
//                createdBlocks.add(imageBlock);
//                lastBlockId = imageBlock.getId();
//            }
//        }
//
//        // Process videos
//        if (videos != null && !videos.isEmpty()) {
//            List<String> videoUrls = uploadFiles(videos, chatbotId, "VIDEO");
//            for (String videoUrl : videoUrls) {
//                BlockDTO videoBlock = createVideoBlock(chatbotId, videoUrl, currentOrder++, lastBlockId);
//                createdBlocks.add(videoBlock);
//                lastBlockId = videoBlock.getId();
//            }
//        }
//
//        // Process GIFs
//        if (gifs != null && !gifs.isEmpty()) {
//            List<String> gifUrls = uploadFiles(gifs, chatbotId, "GIF");
//            for (String gifUrl : gifUrls) {
//                BlockDTO gifBlock = createGifBlock(chatbotId, gifUrl, currentOrder++, lastBlockId);
//                createdBlocks.add(gifBlock);
//                lastBlockId = gifBlock.getId();
//            }
//        }
//
//        // Build response
//        Map<String, Object> response = buildBulkResponse(createdBlocks);
//
//        log.info("✅ Bulk upload complete! Created {} blocks", createdBlocks.size());
//        return ResponseEntity.ok(response);
//    }
//
//    /**
//     * Create TEXT block
//     */
//    private BlockDTO createTextBlock(Long chatbotId, String content, int order, Long previousBlockId) 
//            throws Exception {
//        CreateBlockRequest request = CreateBlockRequest.builder()
//                .chatbotId(chatbotId)
//                .blockType(BlockType.TEXT)
//                .blockOrder(order)
//                .content(content)
//                .build();
//        
//        BlockDTO block = blockService.createBlock(request);
//        
//        // Link to previous block
//        if (previousBlockId != null) {
//            blockService.updateNextBlockId(previousBlockId, block.getId());
//        }
//        
//        return block;
//    }
//
//    /**
//     * Create QUESTION block (INPUT)
//     */
//    private BlockDTO createQuestionBlock(Long chatbotId, String question, int order, Long previousBlockId) 
//            throws Exception {
//        CreateBlockRequest request = CreateBlockRequest.builder()
//                .chatbotId(chatbotId)
//                .blockType(BlockType.QUESTION)
//                .blockOrder(order)
//                .content(question)
//                .build();
//        
//        BlockDTO block = blockService.createBlock(request);
//        
//        // Link to previous block
//        if (previousBlockId != null) {
//            blockService.updateNextBlockId(previousBlockId, block.getId());
//        }
//        
//        log.info("Created QUESTION block: {}", block.getId());
//        return block;
//    }
//
//    /**
//     * Create SET_VARIABLE logic block
//     */
//    private BlockDTO createSetVariableBlock(Long chatbotId, String varName, String varValue, 
//            int order, Long previousBlockId) throws Exception {
//        CreateBlockRequest request = CreateBlockRequest.builder()
//                .chatbotId(chatbotId)
//                .blockType(BlockType.SET_VARIABLE)
//                .blockOrder(order)
//                .variableName(varName)
//                .variableValue(varValue)
//                .build();
//        
//        BlockDTO block = blockService.createBlock(request);
//        
//        // Link to previous block
//        if (previousBlockId != null) {
//            blockService.updateNextBlockId(previousBlockId, block.getId());
//        }
//        
//        log.info("Created SET_VARIABLE block: {} = {}", varName, varValue);
//        return block;
//    }
//
//    /**
//     * Create IMAGE block
//     */
//    private BlockDTO createImageBlock(Long chatbotId, String imageUrl, int order, Long previousBlockId) 
//            throws Exception {
//        CreateBlockRequest request = CreateBlockRequest.builder()
//                .chatbotId(chatbotId)
//                .blockType(BlockType.IMAGE)
//                .blockOrder(order)
//                .content(imageUrl)
//                .build();
//        
//        BlockDTO block = blockService.createBlock(request);
//        
//        // Link to previous block
//        if (previousBlockId != null) {
//            blockService.updateNextBlockId(previousBlockId, block.getId());
//        }
//        
//        return block;
//    }
//
//    /**
//     * Create VIDEO block
//     */
//    private BlockDTO createVideoBlock(Long chatbotId, String videoUrl, int order, Long previousBlockId) 
//            throws Exception {
//        CreateBlockRequest request = CreateBlockRequest.builder()
//                .chatbotId(chatbotId)
//                .blockType(BlockType.VIDEO)
//                .blockOrder(order)
//                .content(videoUrl)
//                .build();
//        
//        BlockDTO block = blockService.createBlock(request);
//        
//        // Link to previous block
//        if (previousBlockId != null) {
//            blockService.updateNextBlockId(previousBlockId, block.getId());
//        }
//        
//        return block;
//    }
//
//    /**
//     * Create GIF block
//     */
//    private BlockDTO createGifBlock(Long chatbotId, String gifUrl, int order, Long previousBlockId) 
//            throws Exception {
//        CreateBlockRequest request = CreateBlockRequest.builder()
//                .chatbotId(chatbotId)
//                .blockType(BlockType.GIF)
//                .blockOrder(order)
//                .content(gifUrl)
//                .build();
//        
//        BlockDTO block = blockService.createBlock(request);
//        
//        // Link to previous block
//        if (previousBlockId != null) {
//            blockService.updateNextBlockId(previousBlockId, block.getId());
//        }
//        
//        return block;
//    }
//
//    /**
//     * Build bulk response
//     */
//    private Map<String, Object> buildBulkResponse(List<BlockDTO> blocks) {
//        List<Map<String, Object>> blockList = new ArrayList<>();
//        
//        for (BlockDTO block : blocks) {
//            Map<String, Object> blockData = new LinkedHashMap<>();
//            blockData.put("id", block.getId());
//            blockData.put("blockType", block.getBlockType().toString());
//            blockData.put("blockOrder", block.getBlockOrder());
//            blockData.put("content", block.getContent());
//            blockData.put("nextBlockId", block.getNextBlockId());
//            
//            // Add variable info for SET_VARIABLE blocks
//            if (block.getBlockType() == BlockType.SET_VARIABLE) {
//                blockData.put("variableName", block.getVariableName());
//                blockData.put("variableValue", block.getVariableValue());
//            }
//            
//            blockList.add(blockData);
//        }
//        
//        Map<String, Object> response = new LinkedHashMap<>();
//        response.put("blocks", blockList);
//        response.put("totalBlocks", blocks.size());
//        response.put("firstBlockId", blocks.isEmpty() ? null : blocks.get(0).getId());
//        response.put("lastBlockId", blocks.isEmpty() ? null : blocks.get(blocks.size() - 1).getId());
//        
//        return response;
//    }
//
//    // Keep existing methods
//    private List<String> uploadFiles(List<MultipartFile> files, Long chatbotId, String fileType) {
//        List<String> urls = new ArrayList<>();
//        for (int i = 0; i < files.size(); i++) {
//            validateFileType(files.get(i), fileType);
//            String url = fileStorageService.storeFile(files.get(i), chatbotId, fileType);
//            urls.add(url);
//            
//            if ("IMAGE".equals(fileType) && (i + 1) % 50 == 0) {
//                log.info("Progress: {}/{} images uploaded", i + 1, files.size());
//            }
//        }
//        return urls;
//    }
//
//    private String extractFileName(String url) {
//        if (url == null) return null;
//        int lastSlash = url.lastIndexOf('/');
//        return lastSlash != -1 ? url.substring(lastSlash + 1) : url;
//    }
//
//    private void validateFileType(MultipartFile file, String blockType) {
//        String contentType = file.getContentType();
//        
//        switch (blockType.toUpperCase()) {
//            case "IMAGE":
//                if (contentType == null || !contentType.startsWith("image/")) {
//                    throw new IllegalArgumentException("Invalid file type. Expected image file.");
//                }
//                break;
//            case "VIDEO":
//                if (contentType == null || !contentType.startsWith("video/")) {
//                    throw new IllegalArgumentException("Invalid file type. Expected video file.");
//                }
//                break;
//            case "GIF":
//                if (!"image/gif".equals(contentType)) {
//                    log.warn("Invalid file type. Expected GIF file");
//                }
//                break;
//            default:
//                throw new IllegalArgumentException("Block type does not support file upload: " + blockType);
//        }
//    }
    
    //////////////////////////////////////////////////////////////
//    @PostMapping("/bulk-upload")
//    @PreAuthorize("isAuthenticated()")
//    public ResponseEntity<Map<String, Object>> createBlockWithBulkContent(
//            @RequestPart(value = "images", required = false) List<MultipartFile> images,
//            @RequestPart(value = "videos", required = false) List<MultipartFile> videos,
//            @RequestPart(value = "gifs", required = false) List<MultipartFile> gifs,
//            @RequestParam(value = "texts", required = false) List<String> texts,
//            @RequestParam(value = "questions", required = false) List<String> questions,
//            @RequestParam(value = "variableNames", required = false) List<String> variableNames,
//            @RequestParam(value = "variableValues", required = false) List<String> variableValues,
//            @RequestParam("chatbotId") Long chatbotId,
//            @RequestParam("blockType") BlockType blockType,
//            @RequestParam("blockOrder") Integer blockOrder,
//            @RequestParam(value = "previousBlockId", required = false) Long previousBlockId) throws Exception {
//
//        log.info("Bulk upload: {} texts, {} images, {} videos, {} gifs, {} questions, {} variables",
//                texts != null ? texts.size() : 0,
//                images != null ? images.size() : 0,
//                videos != null ? videos.size() : 0,
//                gifs != null ? gifs.size() : 0,
//                questions != null ? questions.size() : 0,
//                variableNames != null ? variableNames.size() : 0);
//
//        // Create parent block
//        BlockDTO parentBlock = createParentBlock(chatbotId, blockType, blockOrder, previousBlockId);
//        
//        // Collect all children
//        List<Map<String, Object>> children = new ArrayList<>();
//        int childOrder = 0;
//
//        // Process texts
//        if (texts != null && !texts.isEmpty()) {
//            for (String text : texts) {
//                Map<String, Object> child = new LinkedHashMap<>();
//                child.put("fileName", null);
//                child.put("type", "text");
//                child.put("content", text);
//                child.put("url", null);
//                child.put("order", childOrder++);
//                children.add(child);
//            }
//        }
//
//        // Process images
//        if (images != null && !images.isEmpty()) {
//            List<String> imageUrls = uploadFiles(images, chatbotId, "IMAGE");
//            for (String imageUrl : imageUrls) {
//                Map<String, Object> child = new LinkedHashMap<>();
//                child.put("fileName", extractFileName(imageUrl));
//                child.put("type", "image");
//                child.put("content", null);
//                child.put("url", imageUrl);
//                child.put("order", childOrder++);
//                children.add(child);
//            }
//        }
//
//        // Process videos
//        if (videos != null && !videos.isEmpty()) {
//            List<String> videoUrls = uploadFiles(videos, chatbotId, "VIDEO");
//            for (String videoUrl : videoUrls) {
//                Map<String, Object> child = new LinkedHashMap<>();
//                child.put("fileName", extractFileName(videoUrl));
//                child.put("type", "video");
//                child.put("content", null);
//                child.put("url", videoUrl);
//                child.put("order", childOrder++);
//                children.add(child);
//            }
//        }
//
//        // Process GIFs
//        if (gifs != null && !gifs.isEmpty()) {
//            List<String> gifUrls = uploadFiles(gifs, chatbotId, "GIF");
//            for (String gifUrl : gifUrls) {
//                Map<String, Object> child = new LinkedHashMap<>();
//                child.put("fileName", extractFileName(gifUrl));
//                child.put("type", "gif");
//                child.put("content", null);
//                child.put("url", gifUrl);
//                child.put("order", childOrder++);
//                children.add(child);
//            }
//        }
//
//        // Process questions
//        if (questions != null && !questions.isEmpty()) {
//            for (int i = 0; i < questions.size(); i++) {
//                String question = questions.get(i);
//                
//                Map<String, Object> child = new LinkedHashMap<>();
//                child.put("fileName", null);
//                child.put("type", "question");
//                child.put("content", question);
//                child.put("url", null);
//                child.put("order", childOrder++);
//                children.add(child);
//                
//                // Add variable as child if provided
//                if (variableNames != null && i < variableNames.size()) {
//                    String varName = variableNames.get(i);
//                    String varValue = (variableValues != null && i < variableValues.size()) 
//                        ? variableValues.get(i) 
//                        : "{{input}}";
//                    
//                    Map<String, Object> varChild = new LinkedHashMap<>();
//                    varChild.put("fileName", null);
//                    varChild.put("type", "variable");
//                    varChild.put("content", varName + "=" + varValue);
//                    varChild.put("url", null);
//                    varChild.put("order", childOrder++);
//                    children.add(varChild);
//                }
//            }
//        }
//
//        // Build response in desired format
//        Map<String, Object> response = buildHierarchicalResponse(parentBlock, children);
//
//        log.info("✅ Bulk upload complete! Created parent block {} with {} children", 
//                parentBlock.getId(), children.size());
//        return ResponseEntity.ok(response);
//    }
//
//    /**
//     * Create parent block
//     */
//    private BlockDTO createParentBlock(Long chatbotId, BlockType blockType, int order, Long previousBlockId) 
//            throws Exception {
//        CreateBlockRequest request = CreateBlockRequest.builder()
//                .chatbotId(chatbotId)
//                .blockType(blockType)
//                .blockOrder(order)
//                .build();
//        
//        BlockDTO block = blockService.createBlock(request);
//        
//        // Link to previous block
//        if (previousBlockId != null) {
//            blockService.updateNextBlockId(previousBlockId, block.getId());
//        }
//        
//        return block;
//    }
//
//    /**
//     * Build hierarchical response matching the desired format
//     */
//    private Map<String, Object> buildHierarchicalResponse(BlockDTO parentBlock, List<Map<String, Object>> children) {
//        Map<String, Object> parentData = new LinkedHashMap<>();
//        parentData.put("chatbotId", parentBlock.getChatbotId());
//        parentData.put("blockType", parentBlock.getBlockType().toString());
//        parentData.put("id", parentBlock.getId());
//        parentData.put("blockOrder", parentBlock.getBlockOrder());
//        parentData.put("children", children);
//        
//        // Build connections
//        List<Map<String, Object>> connections = new ArrayList<>();
//        Map<String, Object> connection = new LinkedHashMap<>();
//        connection.put("createdAt", new SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy").format(new Date()));
//        connection.put("nextBlockId", parentBlock.getNextBlockId() != 0 ? parentBlock.getNextBlockId() : 0);
//        connection.put("totalChildren", children.size());
//        connections.add(connection);
//        
//        parentData.put("connections", connections);
//        
//        // Wrap in parent array
//        List<Map<String, Object>> parentArray = new ArrayList<>();
//        parentArray.add(parentData);
//        
//        Map<String, Object> response = new LinkedHashMap<>();
//        response.put("parent", parentArray);
//        
//        return response;
//    }
//
//    // Keep existing helper methods
//    private List<String> uploadFiles(List<MultipartFile> files, Long chatbotId, String fileType) {
//        List<String> urls = new ArrayList<>();
//        for (int i = 0; i < files.size(); i++) {
//            validateFileType(files.get(i), fileType);
//            String url = fileStorageService.storeFile(files.get(i), chatbotId, fileType);
//            urls.add(url);
//            
//            if ("IMAGE".equals(fileType) && (i + 1) % 50 == 0) {
//                log.info("Progress: {}/{} images uploaded", i + 1, files.size());
//            }
//        }
//        return urls;
//    }
//
//    private String extractFileName(String url) {
//        if (url == null) return null;
//        int lastSlash = url.lastIndexOf('/');
//        return lastSlash != -1 ? url.substring(lastSlash + 1) : url;
//    }
//
//    private void validateFileType(MultipartFile file, String blockType) {
//        String contentType = file.getContentType();
//        
//        switch (blockType.toUpperCase()) {
//            case "IMAGE":
//                if (contentType == null || !contentType.startsWith("image/")) {
//                    throw new IllegalArgumentException("Invalid file type. Expected image file.");
//                }
//                break;
//            case "VIDEO":
//                if (contentType == null || !contentType.startsWith("video/")) {
//                    throw new IllegalArgumentException("Invalid file type. Expected video file.");
//                }
//                break;
//            case "GIF":
//                if (!"image/gif".equals(contentType)) {
//                    log.warn("Invalid file type. Expected GIF file");
//                }
//                break;
//            default:
//                throw new IllegalArgumentException("Block type does not support file upload: " + blockType);
//        }
//    }
    
    
//    @PostMapping("/bulk-upload")
//    @PreAuthorize("isAuthenticated()")
//    public ResponseEntity<Map<String, Object>> createBlockWithBulkContent(
//            @RequestPart(value = "images", required = false) List<MultipartFile> images,
//            @RequestPart(value = "videos", required = false) List<MultipartFile> videos,
//            @RequestPart(value = "gifs", required = false) List<MultipartFile> gifs,
//            @RequestParam(value = "texts", required = false) List<String> texts,
//            @RequestParam(value = "questions", required = false) List<String> questions,
//            @RequestParam(value = "variableNames", required = false) List<String> variableNames,
//            @RequestParam(value = "variableValues", required = false) List<String> variableValues,
//            @RequestParam("chatbotId") Long chatbotId,
//            @RequestParam("blockType") BlockType blockType,
//            @RequestParam("blockOrder") Integer blockOrder,
//            @RequestParam(value = "previousBlockId", required = false) Long previousBlockId) throws Exception {
//
//        log.info("Bulk upload: {} texts, {} images, {} videos, {} gifs, {} questions, {} variables",
//                texts != null ? texts.size() : 0,
//                images != null ? images.size() : 0,
//                videos != null ? videos.size() : 0,
//                gifs != null ? gifs.size() : 0,
//                questions != null ? questions.size() : 0,
//                variableNames != null ? variableNames.size() : 0);
//
//        // Collect all children
//        List<Map<String, Object>> children = new ArrayList<>();
//        int childOrder = 0;
//
//        // Process texts
//        if (texts != null && !texts.isEmpty()) {
//            for (String text : texts) {
//                Map<String, Object> child = new LinkedHashMap<>();
//                child.put("fileName", null);
//                child.put("type", "text");
//                child.put("content", text);
//                child.put("url", null);
//                child.put("order", childOrder++);
//                children.add(child);
//            }
//        }
//
//        // Process images
//        if (images != null && !images.isEmpty()) {
//            List<String> imageUrls = uploadFiles(images, chatbotId, "IMAGE");
//            for (String imageUrl : imageUrls) {
//                Map<String, Object> child = new LinkedHashMap<>();
//                child.put("fileName", extractFileName(imageUrl));
//                child.put("type", "image");
//                child.put("content", null);
//                child.put("url", imageUrl);
//                child.put("order", childOrder++);
//                children.add(child);
//            }
//        }
//
//        // Process videos
//        if (videos != null && !videos.isEmpty()) {
//            List<String> videoUrls = uploadFiles(videos, chatbotId, "VIDEO");
//            for (String videoUrl : videoUrls) {
//                Map<String, Object> child = new LinkedHashMap<>();
//                child.put("fileName", extractFileName(videoUrl));
//                child.put("type", "video");
//                child.put("content", null);
//                child.put("url", videoUrl);
//                child.put("order", childOrder++);
//                children.add(child);
//            }
//        }
//
//        // Process GIFs
//        if (gifs != null && !gifs.isEmpty()) {
//            List<String> gifUrls = uploadFiles(gifs, chatbotId, "GIF");
//            for (String gifUrl : gifUrls) {
//                Map<String, Object> child = new LinkedHashMap<>();
//                child.put("fileName", extractFileName(gifUrl));
//                child.put("type", "gif");
//                child.put("content", null);
//                child.put("url", gifUrl);
//                child.put("order", childOrder++);
//                children.add(child);
//            }
//        }
//
//        // Process questions
//        if (questions != null && !questions.isEmpty()) {
//            for (int i = 0; i < questions.size(); i++) {
//                String question = questions.get(i);
//                
//                Map<String, Object> child = new LinkedHashMap<>();
//                child.put("fileName", null);
//                child.put("type", "question");
//                child.put("content", question);
//                child.put("url", null);
//                child.put("order", childOrder++);
//                children.add(child);
//                
//                // Add variable as child if provided
//                if (variableNames != null && i < variableNames.size()) {
//                    String varName = variableNames.get(i);
//                    String varValue = (variableValues != null && i < variableValues.size()) 
//                        ? variableValues.get(i) 
//                        : "{{input}}";
//                    
//                    Map<String, Object> varChild = new LinkedHashMap<>();
//                    varChild.put("fileName", null);
//                    varChild.put("type", "variable");
//                    varChild.put("content", varName + "=" + varValue);
//                    varChild.put("url", null);
//                    varChild.put("order", childOrder++);
//                    children.add(varChild);
//                }
//            }
//        }
//
//        // Convert children to JSON string
//        ObjectMapper objectMapper = new ObjectMapper();
//        String childrenJson = objectMapper.writeValueAsString(children);
//
//        // Create parent block with children stored as JSON in content field
//        CreateBlockRequest request = CreateBlockRequest.builder()
//                .chatbotId(chatbotId)
//                .blockType(blockType)
//                .blockOrder(blockOrder)
//                .content(childrenJson)  // Store children as JSON
//                .build();
//        
//        BlockDTO parentBlock = blockService.createBlock(request);
//        // Link to previous block
////        if (previousBlockId != null) {
////            blockService.updateNextBlockId(previousBlockId, parentBlock.getId());
////        }
//        
//        if (previousBlockId != null) {
//            // 🧩 Case 1: frontend provided previous block
//            blockService.updateNextBlockId(previousBlockId, parentBlock.getId());
//            log.info("🔗 Linked given previous block {} → new block {}", previousBlockId, parentBlock.getId());
//        } else {
//            // 🧠 Case 2: auto-connect to last block of chatbot
//            Optional<Block> lastBlockOpt = blockRepository.findTopByChatbotIdOrderByIdDesc(chatbotId);
//            if (lastBlockOpt.isPresent()) {
//                Block lastBlock = lastBlockOpt.get();
//                if (!lastBlock.getId().equals(parentBlock.getId())) {
//                    blockService.updateNextBlockId(lastBlock.getId(), parentBlock.getId());
//                    log.info("🤖 Auto-linked last block {} → new block {}", lastBlock.getId(), parentBlock.getId());
//                } else {
//                    log.info("🟢 This is the first block for chatbot {}", chatbotId);
//                }
//            } else {
//                log.info("🟢 No previous block found — this is the first block for chatbot {}", chatbotId);
//            }
//        }
//
//        // Build response
//        Map<String, Object> response = buildHierarchicalResponse(parentBlock, children);
//
//        log.info("✅ Bulk upload complete! Created parent block {} with {} children", 
//                parentBlock.getId(), children.size());
//        return ResponseEntity.ok(response);
//    }
//
//    /**
//     * Build hierarchical response matching the desired format
//     */
//    private Map<String, Object> buildHierarchicalResponse(BlockDTO parentBlock, List<Map<String, Object>> children) {
//        Map<String, Object> parentData = new LinkedHashMap<>();
//        parentData.put("chatbotId", parentBlock.getChatbotId());
//        parentData.put("blockType", parentBlock.getBlockType().toString());
//        parentData.put("id", parentBlock.getId());
//        parentData.put("blockOrder", parentBlock.getBlockOrder());
//        parentData.put("children", children);
//        
//        // Build connections
//        List<Map<String, Object>> connections = new ArrayList<>();
//        Map<String, Object> connection = new LinkedHashMap<>();
//        connection.put("createdAt", new SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy").format(new Date()));
//        connection.put("nextBlockId", parentBlock.getNextBlockId() != 0 ? parentBlock.getNextBlockId() : 0);
//        connection.put("totalChildren", children.size());
//        connections.add(connection);
//        
//        parentData.put("connections", connections);
//        
//        // Wrap in parent array
//        List<Map<String, Object>> parentArray = new ArrayList<>();
//        parentArray.add(parentData);
//        
//        Map<String, Object> response = new LinkedHashMap<>();
//        response.put("parent", parentArray);
//        
//        return response;
//    }
//
//    // Keep existing helper methods
//    private List<String> uploadFiles(List<MultipartFile> files, Long chatbotId, String fileType) {
//        List<String> urls = new ArrayList<>();
//        for (int i = 0; i < files.size(); i++) {
//            validateFileType(files.get(i), fileType);
//            String url = fileStorageService.storeFile(files.get(i), chatbotId, fileType);
//            urls.add(url);
//            
//            if ("IMAGE".equals(fileType) && (i + 1) % 50 == 0) {
//                log.info("Progress: {}/{} images uploaded", i + 1, files.size());
//            }
//        }
//        return urls;
//    }
//
//    private String extractFileName(String url) {
//        if (url == null) return null;
//        int lastSlash = url.lastIndexOf('/');
//        return lastSlash != -1 ? url.substring(lastSlash + 1) : url;
//    }
//
//    private void validateFileType(MultipartFile file, String blockType) {
//        String contentType = file.getContentType();
//        
//        switch (blockType.toUpperCase()) {
//            case "IMAGE":
//                if (contentType == null || !contentType.startsWith("image/")) {
//                    throw new IllegalArgumentException("Invalid file type. Expected image file.");
//                }
//                break;
//            case "VIDEO":
//                if (contentType == null || !contentType.startsWith("video/")) {
//                    throw new IllegalArgumentException("Invalid file type. Expected video file.");
//                }
//                break;
//            case "GIF":
//                if (!"image/gif".equals(contentType)) {
//                    log.warn("Invalid file type. Expected GIF file");
//                }
//                break;
//            default:
//                throw new IllegalArgumentException("Block type does not support file upload: " + blockType);
//        }
//    }
    
    

    
//    @PostMapping("/bulk-upload")
//    @PreAuthorize("isAuthenticated()")
//    public ResponseEntity<Map<String, Object>> createBlockWithBulkContent(
//            @RequestPart(value = "images", required = false) List<MultipartFile> images,
//            @RequestPart(value = "videos", required = false) List<MultipartFile> videos,
//            @RequestPart(value = "gifs", required = false) List<MultipartFile> gifs,
//            @RequestParam(value = "textsBefore", required = false) List<String> textsBefore,  // ✅ Changed
//            @RequestParam(value = "textsAfter", required = false) List<String> textsAfter,    // ✅ Changed
//            @RequestParam(value = "questions", required = false) List<String> questions,
//            @RequestParam(value = "variableNames", required = false) List<String> variableNames,
//            @RequestParam(value = "variableValues", required = false) List<String> variableValues,
//            @RequestParam("chatbotId") Long chatbotId,
//            @RequestParam("blockType") BlockType blockType,
//            @RequestParam("blockOrder") Integer blockOrder,
//            @RequestParam(value = "previousBlockId", required = false) Long previousBlockId) throws Exception {
//
//        log.info("Bulk upload: {} textsBefore, {} images, {} videos, {} gifs, {} questions, {} textsAfter",
//                textsBefore != null ? textsBefore.size() : 0,
//                images != null ? images.size() : 0,
//                videos != null ? videos.size() : 0,
//                gifs != null ? gifs.size() : 0,
//                questions != null ? questions.size() : 0,
//                textsAfter != null ? textsAfter.size() : 0);
//
//        // Collect all children IN CORRECT ORDER
//        List<Map<String, Object>> children = new ArrayList<>();
//        int childOrder = 0;
//
//        // ✅ STEP 1: Process texts BEFORE questions
//        if (textsBefore != null && !textsBefore.isEmpty()) {
//            for (String text : textsBefore) {
//                Map<String, Object> child = new LinkedHashMap<>();
//                child.put("fileName", null);
//                child.put("type", "text");
//                child.put("content", text);
//                child.put("url", null);
//                child.put("order", childOrder++);
//                children.add(child);
//            }
//        }
//
//        // STEP 2: Process images
//        if (images != null && !images.isEmpty()) {
//            List<String> imageUrls = uploadFiles(images, chatbotId, "IMAGE");
//            for (String imageUrl : imageUrls) {
//                Map<String, Object> child = new LinkedHashMap<>();
//                child.put("fileName", extractFileName(imageUrl));
//                child.put("type", "image");
//                child.put("content", null);
//                child.put("url", imageUrl);
//                child.put("order", childOrder++);
//                children.add(child);
//            }
//        }
//
//        // STEP 3: Process videos
//        if (videos != null && !videos.isEmpty()) {
//            List<String> videoUrls = uploadFiles(videos, chatbotId, "VIDEO");
//            for (String videoUrl : videoUrls) {
//                Map<String, Object> child = new LinkedHashMap<>();
//                child.put("fileName", extractFileName(videoUrl));
//                child.put("type", "video");
//                child.put("content", null);
//                child.put("url", videoUrl);
//                child.put("order", childOrder++);
//                children.add(child);
//            }
//        }
//
//        // STEP 4: Process GIFs
//        if (gifs != null && !gifs.isEmpty()) {
//            List<String> gifUrls = uploadFiles(gifs, chatbotId, "GIF");
//            for (String gifUrl : gifUrls) {
//                Map<String, Object> child = new LinkedHashMap<>();
//                child.put("fileName", extractFileName(gifUrl));
//                child.put("type", "gif");
//                child.put("content", null);
//                child.put("url", gifUrl);
//                child.put("order", childOrder++);
//                children.add(child);
//            }
//        }
//
//        // ✅ STEP 5: Process questions (in the middle)
//        if (questions != null && !questions.isEmpty()) {
//            for (int i = 0; i < questions.size(); i++) {
//                String question = questions.get(i);
//                
//                Map<String, Object> child = new LinkedHashMap<>();
//                child.put("fileName", null);
//                child.put("type", "question");
//                child.put("content", question);
//                child.put("url", null);
//                child.put("order", childOrder++);
//                children.add(child);
//                
//                // Add variable as child if provided
//                if (variableNames != null && i < variableNames.size()) {
//                    String varName = variableNames.get(i);
//                    String varValue = (variableValues != null && i < variableValues.size()) 
//                        ? variableValues.get(i) 
//                        : "{{input}}";
//                    
//                    Map<String, Object> varChild = new LinkedHashMap<>();
//                    varChild.put("fileName", null);
//                    varChild.put("type", "variable");
//                    varChild.put("content", varName + "=" + varValue);
//                    varChild.put("url", null);
//                    varChild.put("order", childOrder++);
//                    children.add(varChild);
//                }
//            }
//        }
//
//        // ✅ STEP 6: Process texts AFTER questions (at the end)
//        if (textsAfter != null && !textsAfter.isEmpty()) {
//            for (String text : textsAfter) {
//                Map<String, Object> child = new LinkedHashMap<>();
//                child.put("fileName", null);
//                child.put("type", "text");
//                child.put("content", text);
//                child.put("url", null);
//                child.put("order", childOrder++);
//                children.add(child);
//            }
//        }
//
//        // Convert children to JSON string
//        ObjectMapper objectMapper = new ObjectMapper();
//        String childrenJson = objectMapper.writeValueAsString(children);
//
//        // Create parent block with children stored as JSON in content field
//        CreateBlockRequest request = CreateBlockRequest.builder()
//                .chatbotId(chatbotId)
//                .blockType(blockType)
//                .blockOrder(blockOrder)
//                .content(childrenJson)
//                .build();
//        
//        BlockDTO parentBlock = blockService.createBlock(request);
//        
//        if (previousBlockId != null) {
//            blockService.updateNextBlockId(previousBlockId, parentBlock.getId());
//            log.info("🔗 Linked given previous block {} → new block {}", previousBlockId, parentBlock.getId());
//        } else {
//            Optional<Block> lastBlockOpt = blockRepository.findTopByChatbotIdOrderByIdDesc(chatbotId);
//            if (lastBlockOpt.isPresent()) {
//                Block lastBlock = lastBlockOpt.get();
//                if (!lastBlock.getId().equals(parentBlock.getId())) {
//                    blockService.updateNextBlockId(lastBlock.getId(), parentBlock.getId());
//                    log.info("🤖 Auto-linked last block {} → new block {}", lastBlock.getId(), parentBlock.getId());
//                } else {
//                    log.info("🟢 This is the first block for chatbot {}", chatbotId);
//                }
//            } else {
//                log.info("🟢 No previous block found — this is the first block for chatbot {}", chatbotId);
//            }
//        }
//
//        // Build response
//        Map<String, Object> response = buildHierarchicalResponse(parentBlock, children);
//
//        log.info("✅ Bulk upload complete! Created parent block {} with {} children", 
//                parentBlock.getId(), children.size());
//        return ResponseEntity.ok(response);
//    }
//
//    private Map<String, Object> buildHierarchicalResponse(BlockDTO parentBlock, List<Map<String, Object>> children) {
//        Map<String, Object> parentData = new LinkedHashMap<>();
//        parentData.put("chatbotId", parentBlock.getChatbotId());
//        parentData.put("blockType", parentBlock.getBlockType().toString());
//        parentData.put("id", parentBlock.getId());
//        parentData.put("blockOrder", parentBlock.getBlockOrder());
//        parentData.put("children", children);
//        
//        List<Map<String, Object>> connections = new ArrayList<>();
//        Map<String, Object> connection = new LinkedHashMap<>();
//        connection.put("createdAt", new SimpleDateFormat("EEE MMM dd HH:mm:ss zzz yyyy").format(new Date()));
//        connection.put("nextBlockId", parentBlock.getNextBlockId() != 0 ? parentBlock.getNextBlockId() : 0);
//        connection.put("totalChildren", children.size());
//        connections.add(connection);
//        
//        parentData.put("connections", connections);
//        
//        List<Map<String, Object>> parentArray = new ArrayList<>();
//        parentArray.add(parentData);
//        
//        Map<String, Object> response = new LinkedHashMap<>();
//        response.put("parent", parentArray);
//        
//        return response;
//    }
//
//    private List<String> uploadFiles(List<MultipartFile> files, Long chatbotId, String fileType) {
//        List<String> urls = new ArrayList<>();
//        for (int i = 0; i < files.size(); i++) {
//            validateFileType(files.get(i), fileType);
//            String url = fileStorageService.storeFile(files.get(i), chatbotId, fileType);
//            urls.add(url);
//            
//            if ("IMAGE".equals(fileType) && (i + 1) % 50 == 0) {
//                log.info("Progress: {}/{} images uploaded", i + 1, files.size());
//            }
//        }
//        return urls;
//    }
//
//    private String extractFileName(String url) {
//        if (url == null) return null;
//        int lastSlash = url.lastIndexOf('/');
//        return lastSlash != -1 ? url.substring(lastSlash + 1) : url;
//    }
//
//    private void validateFileType(MultipartFile file, String blockType) {
//        String contentType = file.getContentType();
//        
//        switch (blockType.toUpperCase()) {
//            case "IMAGE":
//                if (contentType == null || !contentType.startsWith("image/")) {
//                    throw new IllegalArgumentException("Invalid file type. Expected image file.");
//                }
//                break;
//            case "VIDEO":
//                if (contentType == null || !contentType.startsWith("video/")) {
//                    throw new IllegalArgumentException("Invalid file type. Expected video file.");
//                }
//                break;
//            case "GIF":
//                if (!"image/gif".equals(contentType)) {
//                    log.warn("Invalid file type. Expected GIF file");
//                }
//                break;
//            default:
//                throw new IllegalArgumentException("Block type does not support file upload: " + blockType);
//        }
//    }
//    
    
    
//    @PostMapping("/bulk-upload")
//    @PreAuthorize("isAuthenticated()")
//    public ResponseEntity<Map<String, Object>> createBlockWithFiles(
//            @RequestPart("data") BulkBlockRequest request,
//            @RequestPart(value = "images", required = false) List<MultipartFile> images,
//            @RequestPart(value = "videos", required = false) List<MultipartFile> videos,
//            @RequestPart(value = "gifs", required = false) List<MultipartFile> gifs) throws Exception {
//        
//        log.info("📥 Bulk upload with files: chatbot={}, steps={}, images={}, videos={}, gifs={}", 
//                request.getChatbotId(), 
//                request.getSteps().size(),
//                images != null ? images.size() : 0,
//                videos != null ? videos.size() : 0,
//                gifs != null ? gifs.size() : 0);
//        
//        // Upload files and update steps with URLs
//        List<BulkStep> updatedSteps = new ArrayList<>(request.getSteps());
//        
//        if (images != null && !images.isEmpty()) {
//            List<String> imageUrls = uploadFiles(images, request.getChatbotId(), "IMAGE");
//            addFileSteps(updatedSteps, imageUrls, "image");
//        }
//        
//        if (videos != null && !videos.isEmpty()) {
//            List<String> videoUrls = uploadFiles(videos, request.getChatbotId(), "VIDEO");
//            addFileSteps(updatedSteps, videoUrls, "video");
//        }
//        
//        if (gifs != null && !gifs.isEmpty()) {
//            List<String> gifUrls = uploadFiles(gifs, request.getChatbotId(), "GIF");
//            addFileSteps(updatedSteps, gifUrls, "gif");
//        }
//        
//        request.setSteps(updatedSteps);
//        
//        Block block = blockService.createBulkBlockFromJSON(request);
//        
//        Map<String, Object> response = buildResponse(block);
//        
//        log.info("✅ Bulk upload complete! Created block {}", block.getId());
//        return ResponseEntity.ok(response);
//    }
//    
//    private void addFileSteps(List<BulkStep> steps, List<String> urls, String type) {
//        for (String url : urls) {
//            steps.add(BulkStep.builder()
//                    .type(type)
//                    .url(url)
//                    .fileName(extractFileName(url))
//                    .build());
//        }
//    }
//    
//    private List<String> uploadFiles(List<MultipartFile> files, Long chatbotId, String fileType) {
//        List<String> urls = new ArrayList<>();
//        for (MultipartFile file : files) {
//            validateFileType(file, fileType);
//            String url = fileStorageService.storeFile(file, chatbotId, fileType);
//            urls.add(url);
//        }
//        return urls;
//    }
//    
//    private String extractFileName(String url) {
//        if (url == null) return null;
//        int lastSlash = url.lastIndexOf('/');
//        return lastSlash != -1 ? url.substring(lastSlash + 1) : url;
//    }
//    
//    private void validateFileType(MultipartFile file, String blockType) {
//        String contentType = file.getContentType();
//        switch (blockType.toUpperCase()) {
//            case "IMAGE":
//                if (contentType == null || !contentType.startsWith("image/")) {
//                    throw new IllegalArgumentException("Invalid file type. Expected image file.");
//                }
//                break;
//            case "VIDEO":
//                if (contentType == null || !contentType.startsWith("video/")) {
//                    throw new IllegalArgumentException("Invalid file type. Expected video file.");
//                }
//                break;
//            case "GIF":
//                if (!"image/gif".equals(contentType)) {
//                    log.warn("Invalid file type. Expected GIF file");
//                }
//                break;
//        }
//    }
//    
//    private Map<String, Object> buildResponse(Block block) {
//        // Parse children from content
//        ObjectMapper objectMapper = new ObjectMapper();
//        List<Map<String, Object>> children = new ArrayList<>();
//        
//        try {
//            children = objectMapper.readValue(
//                block.getContent(), 
//                new TypeReference<List<Map<String, Object>>>() {}
//            );
//        } catch (Exception e) {
//            log.error("Failed to parse block content", e);
//        }
//        
//        Map<String, Object> parentData = new LinkedHashMap<>();
//        parentData.put("chatbotId", block.getChatbot().getId());
//        parentData.put("blockType", block.getBlockType().toString());
//        parentData.put("id", block.getId());
//        parentData.put("blockOrder", block.getBlockOrder());
//        parentData.put("children", children);
//        
//        List<Map<String, Object>> connections = new ArrayList<>();
//        Map<String, Object> connection = new LinkedHashMap<>();
//        connection.put("nextBlockId", block.getNextBlockId() != null ? block.getNextBlockId() : 0);
//        connection.put("totalChildren", children.size());
//        connections.add(connection);
//        
//        parentData.put("connections", connections);
//        
//        List<Map<String, Object>> parentArray = new ArrayList<>();
//        parentArray.add(parentData);
//        
//        Map<String, Object> response = new LinkedHashMap<>();
//        response.put("parent", parentArray);
//        
//        return response;
//    }
    
//    @PostMapping(value="/bulk-upload-multi-files")
//    @PreAuthorize("isAuthenticated()")
//    public ResponseEntity<Map<String, Object>> createMultipleBlocksWithFiles(
//            @RequestPart("data") MultiBulkBlockRequest request,
//            @RequestPart(value = "images", required = false) List<MultipartFile> images,
//            @RequestPart(value = "videos", required = false) List<MultipartFile> videos,
//            @RequestPart(value = "gifs", required = false) List<MultipartFile> gifs) throws Exception {
//        
//        log.info("📥 Creating {} blocks with files for chatbot {}", 
//                request.getBlocks().size(), request.getChatbotId());
//        
//        // Upload all files first
//        List<String> imageUrls = new ArrayList<>();
//        List<String> videoUrls = new ArrayList<>();
//        List<String> gifUrls = new ArrayList<>();
//        
//        if (images != null && !images.isEmpty()) {
//            imageUrls = uploadFiles(images, request.getChatbotId(), "IMAGE");
//        }
//        if (videos != null && !videos.isEmpty()) {
//            videoUrls = uploadFiles(videos, request.getChatbotId(), "VIDEO");
//        }
//        if (gifs != null && !gifs.isEmpty()) {
//            gifUrls = uploadFiles(gifs, request.getChatbotId(), "GIF");
//        }
//        
//        List<Block> createdBlocks = new ArrayList<>();
//        Long previousBlockId = null;
//        
//        int imageIndex = 0, videoIndex = 0, gifIndex = 0;
//        
//        for (int i = 0; i < request.getBlocks().size(); i++) {
//            SingleBlockRequest blockReq = request.getBlocks().get(i);
//            List<BulkStep> allSteps = new ArrayList<>(blockReq.getSteps());
//            
//            // Distribute files across blocks based on step type
//            for (BulkStep step : blockReq.getSteps()) {
//                if ("image".equals(step.getType()) && imageIndex < imageUrls.size()) {
//                    step.setUrl(imageUrls.get(imageIndex));
//                    step.setFileName(extractFileName(imageUrls.get(imageIndex)));
//                    imageIndex++;
//                } else if ("video".equals(step.getType()) && videoIndex < videoUrls.size()) {
//                    step.setUrl(videoUrls.get(videoIndex));
//                    step.setFileName(extractFileName(videoUrls.get(videoIndex)));
//                    videoIndex++;
//                } else if ("gif".equals(step.getType()) && gifIndex < gifUrls.size()) {
//                    step.setUrl(gifUrls.get(gifIndex));
//                    step.setFileName(extractFileName(gifUrls.get(gifIndex)));
//                    gifIndex++;
//                }
//            }
//            
//            BulkBlockRequest bulkReq = BulkBlockRequest.builder()
//                    .chatbotId(request.getChatbotId())
//                    .blockType(blockReq.getBlockType())
//                    .blockOrder(blockReq.getBlockOrder())
//                    .content(blockReq.getContent())
//                    .previousBlockId(previousBlockId)
//                    .steps(allSteps)
//                    .build();
//            
//            Block block = blockService.createBulkBlockFromJSON(bulkReq);
//            createdBlocks.add(block);
//            previousBlockId = block.getId();
//            
//            log.info("✅ Created block {}/{}: ID={}", i + 1, request.getBlocks().size(), block.getId());
//        }
//        
//        Map<String, Object> response = new LinkedHashMap<>();
//        response.put("totalBlocks", createdBlocks.size());
//        response.put("blocks", createdBlocks.stream()
//                .map(this::buildResponse)
//                .collect(Collectors.toList()));
//        
//        return ResponseEntity.ok(response);
//    }
//    
//    private List<String> uploadFiles(List<MultipartFile> files, Long chatbotId, String fileType) {
//        List<String> urls = new ArrayList<>();
//        for (MultipartFile file : files) {
//            validateFileType(file, fileType);
//            String url = fileStorageService.storeFile(file, chatbotId, fileType);
//            urls.add(url);
//        }
//        return urls;
//    }
//    
//    private String extractFileName(String url) {
//        if (url == null) return null;
//        int lastSlash = url.lastIndexOf('/');
//        return lastSlash != -1 ? url.substring(lastSlash + 1) : url;
//    }
//    
//    private void validateFileType(MultipartFile file, String blockType) {
//        String contentType = file.getContentType();
//        switch (blockType.toUpperCase()) {
//            case "IMAGE":
//                if (contentType == null || !contentType.startsWith("image/")) {
//                    throw new IllegalArgumentException("Invalid file type. Expected image file.");
//                }
//                break;
//            case "VIDEO":
//                if (contentType == null || !contentType.startsWith("video/")) {
//                    throw new IllegalArgumentException("Invalid file type. Expected video file.");
//                }
//                break;
//            case "GIF":
//                if (!"image/gif".equals(contentType)) {
//                    log.warn("Invalid file type. Expected GIF file");
//                }
//                break;
//        }
//    }
//    
//    private Map<String, Object> buildResponse(Block block) {
//        ObjectMapper objectMapper = new ObjectMapper();
//        List<Map<String, Object>> children = new ArrayList<>();
//        
//        try {
//            children = objectMapper.readValue(
//                block.getContent(), 
//                new TypeReference<List<Map<String, Object>>>() {}
//            );
//        } catch (Exception e) {
//            log.error("Failed to parse block content", e);
//        }
//        
//        Map<String, Object> parentData = new LinkedHashMap<>();
//        parentData.put("chatbotId", block.getChatbot().getId());
//        parentData.put("blockType", block.getBlockType().toString());
//        parentData.put("id", block.getId());
//        parentData.put("content",block.getContent());
//        parentData.put("blockOrder", block.getBlockOrder());
//        parentData.put("children", children);
//        
//        List<Map<String, Object>> connections = new ArrayList<>();
//        Map<String, Object> connection = new LinkedHashMap<>();
//        connection.put("nextBlockId", block.getNextBlockId() != null ? block.getNextBlockId() : 0);
//        connection.put("totalChildren", children.size());
//        connections.add(connection);
//        
//        parentData.put("connections", connections);
//        
//        List<Map<String, Object>> parentArray = new ArrayList<>();
//        parentArray.add(parentData);
//        
//        Map<String, Object> response = new LinkedHashMap<>();
//        response.put("parent", parentArray);
//        
//        return response;
//    }
    
//    @PostMapping("/bulk-upload-multi-files")
//    @PreAuthorize("isAuthenticated()")
//    public ResponseEntity<Map<String, Object>> createMultipleBlocksWithFiles(
//            @RequestPart("data") MultiBulkBlockRequest request,
//            @RequestPart(value = "images", required = false) List<MultipartFile> images,
//            @RequestPart(value = "videos", required = false) List<MultipartFile> videos,
//            @RequestPart(value = "gifs", required = false) List<MultipartFile> gifs) throws Exception {
//        
//        log.info("📥 Creating {} blocks with files for chatbot {}", 
//                request.getBlocks().size(), request.getChatbotId());
//        
//        // Upload all files first
//        List<String> imageUrls = new ArrayList<>();
//        List<String> videoUrls = new ArrayList<>();
//        List<String> gifUrls = new ArrayList<>();
//        
//        if (images != null && !images.isEmpty()) {
//            imageUrls = uploadFiles(images, request.getChatbotId(), "IMAGE");
//        }
//        if (videos != null && !videos.isEmpty()) {
//            videoUrls = uploadFiles(videos, request.getChatbotId(), "VIDEO");
//        }
//        if (gifs != null && !gifs.isEmpty()) {
//            gifUrls = uploadFiles(gifs, request.getChatbotId(), "GIF");
//        }
//        
//        List<Block> createdBlocks = new ArrayList<>();
//        Long previousBlockId = null;
//        
//        int imageIndex = 0, videoIndex = 0, gifIndex = 0;
//        
//        for (int i = 0; i < request.getBlocks().size(); i++) {
//            SingleBlockRequest blockReq = request.getBlocks().get(i);
//            List<BulkStep> allSteps = new ArrayList<>(blockReq.getSteps());
//            
//            // Distribute files across blocks based on step type
//            for (BulkStep step : blockReq.getSteps()) {
//                if ("image".equals(step.getType()) && imageIndex < imageUrls.size()) {
//                    step.setUrl(imageUrls.get(imageIndex));
//                    step.setFileName(extractFileName(imageUrls.get(imageIndex)));
//                    imageIndex++;
//                } else if ("video".equals(step.getType()) && videoIndex < videoUrls.size()) {
//                    step.setUrl(videoUrls.get(videoIndex));
//                    step.setFileName(extractFileName(videoUrls.get(videoIndex)));
//                    videoIndex++;
//                } else if ("gif".equals(step.getType()) && gifIndex < gifUrls.size()) {
//                    step.setUrl(gifUrls.get(gifIndex));
//                    step.setFileName(extractFileName(gifUrls.get(gifIndex)));
//                    gifIndex++;
//                }
//            }
//            
//            BulkBlockRequest bulkReq = BulkBlockRequest.builder()
//                    .chatbotId(request.getChatbotId())
//                    .blockType(blockReq.getBlockType())
//                    .blockOrder(blockReq.getBlockOrder())
//                    .previousBlockId(previousBlockId)
//                    .steps(allSteps)
//                    .build();
//            
//            Block block = blockService.createBulkBlockFromJSON(bulkReq);
//            createdBlocks.add(block);
//            previousBlockId = block.getId();
//            
//            log.info("✅ Created block {}/{}: ID={}", i + 1, request.getBlocks().size(), block.getId());
//        }
//        
//        Map<String, Object> response = new LinkedHashMap<>();
//        response.put("totalBlocks", createdBlocks.size());
//        response.put("blocks", createdBlocks.stream()
//                .map(this::buildResponse)
//                .collect(Collectors.toList()));
//        
//        return ResponseEntity.ok(response);
//    }
//    
//    private List<String> uploadFiles(List<MultipartFile> files, Long chatbotId, String fileType) {
//        List<String> urls = new ArrayList<>();
//        for (MultipartFile file : files) {
//            validateFileType(file, fileType);
//            String url = fileStorageService.storeFile(file, chatbotId, fileType);
//            urls.add(url);
//        }
//        return urls;
//    }
//    
//    private String extractFileName(String url) {
//        if (url == null) return null;
//        int lastSlash = url.lastIndexOf('/');
//        return lastSlash != -1 ? url.substring(lastSlash + 1) : url;
//    }
//    
//    private void validateFileType(MultipartFile file, String blockType) {
//        String contentType = file.getContentType();
//        switch (blockType.toUpperCase()) {
//            case "IMAGE":
//                if (contentType == null || !contentType.startsWith("image/")) {
//                    throw new IllegalArgumentException("Invalid file type. Expected image file.");
//                }
//                break;
//            case "VIDEO":
//                if (contentType == null || !contentType.startsWith("video/")) {
//                    throw new IllegalArgumentException("Invalid file type. Expected video file.");
//                }
//                break;
//            case "GIF":
//                if (!"image/gif".equals(contentType)) {
//                    log.warn("Invalid file type. Expected GIF file");
//                }
//                break;
//        }
//    }
//    
//    private Map<String, Object> buildResponse(Block block) {
//        ObjectMapper objectMapper = new ObjectMapper();
//        List<Map<String, Object>> children = new ArrayList<>();
//        
//        try {
//            children = objectMapper.readValue(
//                block.getContent(), 
//                new TypeReference<List<Map<String, Object>>>() {}
//            );
//        } catch (Exception e) {
//            log.error("Failed to parse block content", e);
//        }
//        
//        Map<String, Object> parentData = new LinkedHashMap<>();
//        parentData.put("chatbotId", block.getChatbot().getId());
//        parentData.put("blockType", block.getBlockType().toString());
//        parentData.put("id", block.getId());
//        parentData.put("content", block.getName());  // ✅ Added - block description/title
//        parentData.put("blockOrder", block.getBlockOrder());
//        parentData.put("children", children);
//        
//        List<Map<String, Object>> connections = new ArrayList<>();
//        Map<String, Object> connection = new LinkedHashMap<>();
//        connection.put("nextBlockId", block.getNextBlockId() != null ? block.getNextBlockId() : 0);
//        connection.put("totalChildren", children.size());
//        connections.add(connection);
//        
//        parentData.put("connections", connections);
//        
//        List<Map<String, Object>> parentArray = new ArrayList<>();
//        parentArray.add(parentData);
//        
//        Map<String, Object> response = new LinkedHashMap<>();
//        response.put("parent", parentArray);
//        
//        return response;
//    }

    @PostMapping(value="/bulk-upload-multi-files",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> createMultipleBlocksWithFiles(
            @RequestPart("data") MultiBulkBlockRequest request,
            @RequestPart(value = "images", required = false) List<MultipartFile> images,
            @RequestPart(value = "videos", required = false) List<MultipartFile> videos,
            @RequestPart(value = "gifs", required = false) List<MultipartFile> gifs) throws Exception {
        
        log.info("📥 Creating {} blocks with files for chatbot {}", 
                request.getBlocks().size(), request.getChatbotId());
        
        // Upload all files first
        List<String> imageUrls = new ArrayList<>();
        List<String> videoUrls = new ArrayList<>();
        List<String> gifUrls = new ArrayList<>();
        
        if (images != null && !images.isEmpty()) {
            imageUrls = uploadFiles(images, request.getChatbotId(), "IMAGE");
        }
        if (videos != null && !videos.isEmpty()) {
            videoUrls = uploadFiles(videos, request.getChatbotId(), "VIDEO");
        }
        if (gifs != null && !gifs.isEmpty()) {
            gifUrls = uploadFiles(gifs, request.getChatbotId(), "GIF");
        }
        
        List<Block> createdBlocks = new ArrayList<>();
        Long previousBlockId = null;
        
        int imageIndex = 0, videoIndex = 0, gifIndex = 0;
        
        for (int i = 0; i < request.getBlocks().size(); i++) {
            SingleBlockRequest blockReq = request.getBlocks().get(i);
            List<BulkStep> allSteps = new ArrayList<>(blockReq.getSteps());
            
            // Distribute files across blocks based on step type
            for (BulkStep step : blockReq.getSteps()) {
                if ("image".equals(step.getType()) && imageIndex < imageUrls.size()) {
                    step.setUrl(imageUrls.get(imageIndex));
                    step.setFileName(extractFileName(imageUrls.get(imageIndex)));
                    imageIndex++;
                } else if ("video".equals(step.getType()) && videoIndex < videoUrls.size()) {
                    step.setUrl(videoUrls.get(videoIndex));
                    step.setFileName(extractFileName(videoUrls.get(videoIndex)));
                    videoIndex++;
                } else if ("gif".equals(step.getType()) && gifIndex < gifUrls.size()) {
                    step.setUrl(gifUrls.get(gifIndex));
                    step.setFileName(extractFileName(gifUrls.get(gifIndex)));
                    gifIndex++;
                }
            }
            
            BulkBlockRequest bulkReq = BulkBlockRequest.builder()
                    .chatbotId(request.getChatbotId())
                    .blockType(blockReq.getBlockType())
                    .blockOrder(blockReq.getBlockOrder())
                    .content(blockReq.getContent())  // ✅ Pass content
                    .previousBlockId(previousBlockId)
                    .steps(allSteps)
                    .build();
            
            Block block = blockService.createBulkBlockFromJSON(bulkReq);
            createdBlocks.add(block);
            previousBlockId = block.getId();
            
            log.info("✅ Created block {}/{}: ID={}, content={}", 
                    i + 1, request.getBlocks().size(), block.getId(), block.getName());
        }
        
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("totalBlocks", createdBlocks.size());
        response.put("blocks", createdBlocks.stream()
                .map(this::buildResponse)
                .collect(Collectors.toList()));
        
        return ResponseEntity.ok(response);
    }
    
    private List<String> uploadFiles(List<MultipartFile> files, Long chatbotId, String fileType) {
        List<String> urls = new ArrayList<>();
        for (MultipartFile file : files) {
            validateFileType(file, fileType);
            String url = fileStorageService.storeFile(file, chatbotId, fileType);
            urls.add(url);
        }
        return urls;
    }
    
    private String extractFileName(String url) {
        if (url == null) return null;
        int lastSlash = url.lastIndexOf('/');
        return lastSlash != -1 ? url.substring(lastSlash + 1) : url;
    }
    
    private void validateFileType(MultipartFile file, String blockType) {
        String contentType = file.getContentType();
        switch (blockType.toUpperCase()) {
            case "IMAGE":
                if (contentType == null || !contentType.startsWith("image/")) {
                    throw new IllegalArgumentException("Invalid file type. Expected image file.");
                }
                break;
            case "VIDEO":
                if (contentType == null || !contentType.startsWith("video/")) {
                    throw new IllegalArgumentException("Invalid file type. Expected video file.");
                }
                break;
            case "GIF":
                if (!"image/gif".equals(contentType)) {
                    log.warn("Invalid file type. Expected GIF file");
                }
                break;
        }
    }
    
    private Map<String, Object> buildResponse(Block block) {
        ObjectMapper objectMapper = new ObjectMapper();
        List<Map<String, Object>> children = new ArrayList<>();
        
        try {
            children = objectMapper.readValue(
                block.getContent(), 
                new TypeReference<List<Map<String, Object>>>() {}
            );
        } catch (Exception e) {
            log.error("Failed to parse block content", e);
        }
        
        Map<String, Object> parentData = new LinkedHashMap<>();
        parentData.put("chatbotId", block.getChatbot().getId());
        parentData.put("blockType", block.getBlockType().toString());
        parentData.put("id", block.getId());
        parentData.put("content", block.getName());  // ✅ Added - block description/title
        parentData.put("blockOrder", block.getBlockOrder());
        parentData.put("children", children);
        
        List<Map<String, Object>> connections = new ArrayList<>();
        Map<String, Object> connection = new LinkedHashMap<>();
        connection.put("nextBlockId", block.getNextBlockId() != null ? block.getNextBlockId() : 0);
        connection.put("totalChildren", children.size());
        connections.add(connection);
        
        parentData.put("connections", connections);
        
        List<Map<String, Object>> parentArray = new ArrayList<>();
        parentArray.add(parentData);
        
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("parent", parentArray);
        
        return response;
    }

}