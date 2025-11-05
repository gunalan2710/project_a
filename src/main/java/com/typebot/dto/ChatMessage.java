package com.typebot.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {
    private String type;  // text, image, video, gif, question
    private String content;
    private String url;
    private String fileName;
    private Integer order;
}