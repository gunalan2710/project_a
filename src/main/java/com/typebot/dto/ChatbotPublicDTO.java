package com.typebot.dto;

import lombok.*;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChatbotPublicDTO {
    private Long id;
    private String name;
    private String theme;
    private List<BlockDTO> blocks;
    
    
    
    
    
    
}
