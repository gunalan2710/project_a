package com.typebot.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BulkStep {
    private String type;           // "text", "question", "image", "video", "gif"
    private String content;        // For text/question
    private String variableName;   // For question (to save answer)
    private String fileName;       // For files (will be set after upload)
    private String url;            // For files (will be set after upload)
}