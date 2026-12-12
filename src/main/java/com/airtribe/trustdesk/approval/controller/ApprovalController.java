
package com.airtribe.trustdesk.approval.controller;

import com.airtribe.trustdesk.approval.dto.ApprovalRequest;
import com.airtribe.trustdesk.approval.dto.ApprovalResponse;
import com.airtribe.trustdesk.approval.service.ApprovalService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.airtribe.trustdesk.approval.dto.ApprovalReviewRequest;

import java.util.List;

@RestController
@RequestMapping("/api/approvals")
public class ApprovalController {

    private final ApprovalService approvalService;

    public ApprovalController(ApprovalService approvalService) {
        this.approvalService = approvalService;
    }

    @GetMapping
    public ResponseEntity<List<ApprovalResponse>> getAllApprovals() {
        return ResponseEntity.ok(approvalService.getAllApprovals());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApprovalResponse> getApprovalById(
            @PathVariable Long id) {
        return ResponseEntity.ok(approvalService.getApprovalById(id));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<ApprovalResponse>> getApprovalsByStatus(
            @PathVariable String status) {
        return ResponseEntity.ok(approvalService.getApprovalsByStatus(status));
    }

    @PostMapping
    public ResponseEntity<ApprovalResponse> createApproval(
            @Valid @RequestBody ApprovalRequest request) {
        ApprovalResponse response = approvalService.createApproval(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @PutMapping("/{id}/approve")
    public ResponseEntity<ApprovalResponse> approveApproval(
            @PathVariable Long id,
            @Valid @RequestBody ApprovalReviewRequest request) {

        return ResponseEntity.ok(
                approvalService.approveApproval(id, request)
        );
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<ApprovalResponse> rejectApproval(
            @PathVariable Long id,
            @Valid @RequestBody ApprovalReviewRequest request) {

        return ResponseEntity.ok(
                approvalService.rejectApproval(id, request)
        );
    }
}
