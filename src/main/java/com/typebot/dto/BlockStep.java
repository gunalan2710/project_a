package com.typebot.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlockStep {
    private String fileName;
    private String type; // "text", "question", "variable"
    private String content;
    private String url;
    private Integer order;
}