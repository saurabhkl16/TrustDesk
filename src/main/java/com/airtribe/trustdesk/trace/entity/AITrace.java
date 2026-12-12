package com.airtribe.trustdesk.trace.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "ai_traces")
public class AITrace {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ticketId;

    private String runType;

    @Column(columnDefinition = "TEXT")
    private String retrievedDocumentIds;

    @Column(columnDefinition = "TEXT")
    private String toolActions;

    private String guardrailResult;

    private String finalStatus;

    private LocalDateTime createdAt;

    public AITrace() {
    }

    @PrePersist
    public void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}