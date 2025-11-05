//package com.typebot.model;
//
//import jakarta.persistence.*;
//import lombok.*;
//import org.hibernate.annotations.CreationTimestamp;
//import org.hibernate.annotations.JdbcTypeCode;
//import org.hibernate.annotations.UpdateTimestamp;
//import org.hibernate.type.SqlTypes;
//
//import com.typebot.Enum.LogicType;
//
//import java.time.LocalDateTime;
//
//@Entity
//@Table(name = "logic_blocks")
//@Data
//@Builder
//@NoArgsConstructor
//@AllArgsConstructor
//public class LogicBlock {
//    
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//    
//    @ManyToOne
//    @JoinColumn(name = "chatbot_id", nullable = false)
//    private Chatbot chatbot;
//    
//    @Enumerated(EnumType.STRING)
//    @Column(nullable = false)
//    private LogicType logicType;
//    
//    @Column(nullable = false)
//    private Integer blockOrder;
//    
//    private String name;  // e.g., "Check if premium user"
//    
//    @Column(columnDefinition = "TEXT")
//    private String condition;  // JavaScript expression or condition
//    
//    @JdbcTypeCode(SqlTypes.JSON)
//    @Column(columnDefinition = "json")
//    private String configuration;  // Type-specific config
//    
//    private Long trueBlockId;   // Next block if condition is true
//    private Long falseBlockId;  // Next block if condition is false
//    
//    private String variableName;  // For SET_VARIABLE type
//    private String variableValue; // For SET_VARIABLE type
//    
//    @CreationTimestamp
//    private LocalDateTime createdAt;
//    
//    @UpdateTimestamp
//    private LocalDateTime updatedAt;
//}