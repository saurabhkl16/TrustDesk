
package com.airtribe.trustdesk.approval.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "approvals")
public class Approval {

    @Setter
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ticketId;

    @Column(unique = true)
    private String idempotencyKey;

    private String actionType;

    @Column(columnDefinition = "TEXT")
    private String reason;

    private String status;

    private String requestedBy;

    private String reviewedBy;

    private LocalDateTime createdAt;

    private LocalDateTime reviewedAt;

    public Approval() {
    }

    @PrePersist
    public void onCreate() {
        this.createdAt = LocalDateTime.now();

        if (this.status == null) {
            this.status = "PENDING";
        }
    }
}
