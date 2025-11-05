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
public class BulkBlockData {
    private BlockType blockType;
    private Integer blockOrder;
    private List<BulkStep> steps;
}