package com.typebot.dto;

import java.util.Map;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReorderBlocksRequest {
    @NotNull
    private Long chatbotId;
    private Map<Long, Integer> blockOrders;
    

    
}