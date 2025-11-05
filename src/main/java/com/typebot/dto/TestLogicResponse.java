package com.typebot.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TestLogicResponse {
    private Boolean success;
    private String result;
    private Long nextBlockId;
    private String message;
}