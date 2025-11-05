//package com.typebot.model;
//
//import java.time.LocalDateTime;
//import java.util.HashMap;
//import java.util.Map;
//
//import org.springframework.data.annotation.CreatedDate;
//
//import com.fasterxml.jackson.core.JsonProcessingException;
//import com.fasterxml.jackson.core.type.TypeReference;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import com.typebot.exception.JsonMapConverter;
//
//import jakarta.persistence.AttributeConverter;
//import jakarta.persistence.Column;
//import jakarta.persistence.Convert;
//import jakarta.persistence.Converter;
//import jakarta.persistence.Entity;
//import jakarta.persistence.GeneratedValue;
//import jakarta.persistence.GenerationType;
//import jakarta.persistence.Id;
//import jakarta.persistence.Table;
//import lombok.Data;
//
//@Entity
//@Table(name = "chat_sessions")
//@Data
//public class ChatSession {
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//    
//    @Column(unique = true, nullable = false)
//    private String sessionId;
//    
//    @Column(nullable = false)
//    private Long chatbotId;
//    
//    private Long currentBlockId;
//    
//    @Column(columnDefinition = "TEXT")
//    private String currentVariableName;
//    
//    private boolean waitingForInput;
//    
//    @Convert(converter = JsonMapConverter.class)
//    @Column(columnDefinition = "TEXT")
//    private Map<String, String> variables = new HashMap<>();
//    
//    @CreatedDate
//    private LocalDateTime createdAt;
//    
//    private LocalDateTime lastAccessedAt;
//}