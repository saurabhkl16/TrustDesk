
package com.airtribe.trustdesk.approval.dto;

import jakarta.validation.constraints.NotBlank;

public record ApprovalReviewRequest(

        @NotBlank(message = "Reviewer name is required")
        String reviewedBy

) {
}
