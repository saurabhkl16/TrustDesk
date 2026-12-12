
package com.airtribe.trustdesk.approval.dto;

import jakarta.validation.constraints.NotBlank;

public record ApprovalRequest(

        @NotBlank(message = "Ticket ID is required")
        String ticketId,

        @NotBlank(message = "Action type is required")
        String actionType,

        @NotBlank(message = "Reason is required")
        String reason,

        @NotBlank(message = "Requested by is required")
        String requestedBy

) {
}
