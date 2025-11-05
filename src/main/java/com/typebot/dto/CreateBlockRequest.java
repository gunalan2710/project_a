package com.typebot.dto;

import java.time.LocalDateTime;

import com.typebot.Enum.BlockType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateBlockRequest {
	@NotNull
	private Long chatbotId;
	@NotNull
	private Integer blockOrder;
	@NotNull(message = "Content cannot be null")
	private BlockType blockType;
	private String content;

	private long nextBlockId;
	private String name;
	private String condition;
	private String configuration;
	private Long trueBlockId;
	private Long falseBlockId;
	private String variableName;
	private String variableValue;
    private LocalDateTime createdAt;
    	
    
}