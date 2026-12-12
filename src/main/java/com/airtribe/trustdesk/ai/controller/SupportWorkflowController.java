
package com.airtribe.trustdesk.ai.controller;

import com.airtribe.trustdesk.ai.dto.SupportWorkflowResponse;
import com.airtribe.trustdesk.ai.service.SupportWorkflowService;

import jakarta.validation.constraints.NotBlank;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai/support")
public class SupportWorkflowController {

    private final SupportWorkflowService supportWorkflowService;

    public SupportWorkflowController(
            SupportWorkflowService supportWorkflowService) {
        this.supportWorkflowService = supportWorkflowService;
    }

    public record SupportRequest(
            @NotBlank(message = "Ticket ID is required")
            String ticketId,
            Integer topK
    ) {}

    @PostMapping("/process")
    public ResponseEntity<SupportWorkflowResponse> processTicket(
            @RequestBody SupportRequest request) {

        int topK = request.topK() == null
                ? 5
                : Math.max(1, Math.min(request.topK(), 20));

        SupportWorkflowResponse response =
                supportWorkflowService.processTicket(
                        request.ticketId(),
                        topK
                );

        return ResponseEntity.ok(response);
    }
}
