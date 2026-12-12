package com.airtribe.trustdesk.toolaction.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(
        name = "tool_actions",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "idempotency_key"),
                @UniqueConstraint(columnNames = "approval_id")
        }
)
public class ToolAction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "approval_id", nullable = false)
    private Long approvalId;

    private String ticketId;

    private String actionType;

    private String status;

    @Column(name = "idempotency_key", nullable = false)
    private String idempotencyKey;

    @Column(columnDefinition = "TEXT")
    private String result;

    private LocalDateTime executedAt;

    public ToolAction() {
    }

    @PrePersist
    public void onCreate() {
        if (this.executedAt == null) {
            this.executedAt = LocalDateTime.now();
        }
    }
}