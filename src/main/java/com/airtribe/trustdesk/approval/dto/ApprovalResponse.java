
package com.airtribe.trustdesk.approval.dto;

import java.time.LocalDateTime;

public record ApprovalResponse(
        Long id,
        String ticketId,
        String actionType,
        String reason,
        String status,
        String requestedBy,
        String reviewedBy,
        LocalDateTime createdAt,
        LocalDateTime reviewedAt
) {
}
