package com.typebot.dto;

import lombok.Data;
import java.util.Map;

@Data
public class TestLogicRequest {
    private Map<String, Object> variables;  // Test data
}