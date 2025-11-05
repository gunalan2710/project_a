package com.typebot.dto;

import com.typebot.Enum.BlockType;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateBlockRequest {
    private BlockType blockType;
    private String content;
    private long nextBlockId;
    

    
    
}