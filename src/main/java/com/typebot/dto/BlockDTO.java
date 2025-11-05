package com.typebot.dto;

import java.time.LocalDateTime;

import com.typebot.Enum.BlockType;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BlockDTO {
    private Long id;
    private Integer blockOrder;
    private Long chatbotId;
    private BlockType blockType;
    private String content;
    private long nextBlockId;
    private String name;
    private String condition;
    private String configuration;
    private Long trueBlockId;
    private Long falseBlockId;
    private String variableName;
    private String variableValue;
    private LocalDateTime createdAt;
    

    
    
}
