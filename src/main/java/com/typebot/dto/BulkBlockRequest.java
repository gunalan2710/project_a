package com.typebot.dto;

import java.util.List;

import com.typebot.Enum.BlockType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BulkBlockRequest {
    private Long chatbotId;
    private BlockType blockType;
    private String content;
    private Integer blockOrder = 0;
    private Long previousBlockId;
    private List<BulkStep> steps;
}