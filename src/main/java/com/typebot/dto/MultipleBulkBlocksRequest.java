package com.typebot.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MultipleBulkBlocksRequest {
    private Long chatbotId;
    private List<BulkBlockData> blocks;  // Multiple blocks
}