package com.typebot.dto;

import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatExecutionResponse {
    private String sessionId;
    private Long currentBlockId;
    private Long nextBlockId;
    private String blockType;
    private List<ChatMessage> messages;
    private boolean waitingForInput;
    private String currentQuestion;
    private String currentVariableName;
    private Map<String, String> variables;
    private boolean isConversationEnd;
}