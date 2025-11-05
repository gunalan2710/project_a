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
public class SingleBlockRequest {
    private BlockType blockType;
    private Integer blockOrder;
    private String content;
    private List<BulkStep> steps;
}