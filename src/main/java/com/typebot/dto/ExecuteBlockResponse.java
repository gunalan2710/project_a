package com.typebot.dto;

import java.util.Map;

import com.typebot.Enum.BlockType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ExecuteBlockResponse {
    private Long currentBlockId;
    private String nextBlockId;
    private BlockType blockType;
    private String content;
    
//    private List<OptionDTO> options;  // For CHOICE blocks
    
    private String inputType;  // For QUESTION blocks
    
    private Boolean isConversationEnd;  // Add this field
    
    private Map<String, Object> metadata;

    
    
}