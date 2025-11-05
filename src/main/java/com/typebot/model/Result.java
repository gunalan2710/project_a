package com.typebot.model;

import lombok.*;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "results")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Result {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "chatbot_id", nullable = false)
    private Chatbot chatbot;

    @Column(nullable = false)
    private String sessionId;

    @Column(columnDefinition = "TEXT")
    private String answers;

    @Column(nullable = false)
    @Builder.Default
    private Double completionRate = 0.0;

    @Column(nullable = false)
    @Builder.Default
    private String status = "ACTIVE";

    private LocalDateTime startedAt;
    private LocalDateTime completedAt;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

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
//	public String getSessionId() {
//		return sessionId;
//	}
//
//	public void setSessionId(String sessionId) {
//		this.sessionId = sessionId;
//	}
//
//	public String getAnswers() {
//		return answers;
//	}
//
//	public void setAnswers(String answers) {
//		this.answers = answers;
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
//	public String getStatus() {
//		return status;
//	}
//
//	public void setStatus(String status) {
//		this.status = status;
//	}
//
//	public LocalDateTime getStartedAt() {
//		return startedAt;
//	}
//
//	public void setStartedAt(LocalDateTime startedAt) {
//		this.startedAt = startedAt;
//	}
//
//	public LocalDateTime getCompletedAt() {
//		return completedAt;
//	}
//
//	public void setCompletedAt(LocalDateTime completedAt) {
//		this.completedAt = completedAt;
//	}
//
//	public LocalDateTime getCreatedAt() {
//		return createdAt;
//	}
//
//	public void setCreatedAt(LocalDateTime createdAt) {
//		this.createdAt = createdAt;
//	}
//
//	public LocalDateTime getUpdatedAt() {
//		return updatedAt;
//	}
//
//	public void setUpdatedAt(LocalDateTime updatedAt) {
//		this.updatedAt = updatedAt;
//	}
    
    
}
