package com.typebot.model;

import lombok.*;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import com.typebot.Enum.BlockType;

import java.time.LocalDateTime;

@Entity
@Table(name = "blocks")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Block {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "chatbot_id", nullable = false)
    private Chatbot chatbot;

    @Column(nullable = false)
    private Integer blockOrder;

    private BlockType blockType;

    @Column(columnDefinition = "TEXT")
    private String content;

 // For logic blocks
    private String variableName;
    private String variableValue;
    private String condition;
    private String name;
    // Navigation
    private Long nextBlockId;      // Changed to Long
    private Long trueBlockId;      // For CONDITION blocks
    private Long falseBlockId;     // For CONDITION blocks
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "json")
    private String configuration;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
    
    @Transient
    private String tempChildrenJson;




    
    
}
