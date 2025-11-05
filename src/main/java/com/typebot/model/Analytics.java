package com.typebot.model;

import lombok.*;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "analytics")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Analytics {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "chatbot_id", nullable = false)
    private Chatbot chatbot;

    private Long totalSessions;
    private Long completedSessions;
    private Double completionRate;

    @CreationTimestamp
    private LocalDateTime createdAt;

//	public Long getId() {
//		return id;
//	}
//
//	public void setId(Long id) {
//		this.id = id;
//	}
//
//	public Chatbot getChatbot() {
//		return chatbot;
//	}
//
//	public void setChatbot(Chatbot chatbot) {
//		this.chatbot = chatbot;
//	}
//
//	public Long getTotalSessions() {
//		return totalSessions;
//	}
//
//	public void setTotalSessions(Long totalSessions) {
//		this.totalSessions = totalSessions;
//	}
//
//	public Long getCompletedSessions() {
//		return completedSessions;
//	}
//
//	public void setCompletedSessions(Long completedSessions) {
//		this.completedSessions = completedSessions;
//	}
//
//	public Double getCompletionRate() {
//		return completionRate;
//	}
//
//	public void setCompletionRate(Double completionRate) {
//		this.completionRate = completionRate;
//	}
//
//	public LocalDateTime getCreatedAt() {
//		return createdAt;
//	}
//
//	public void setCreatedAt(LocalDateTime createdAt) {
//		this.createdAt = createdAt;
//	}
    
    
}
