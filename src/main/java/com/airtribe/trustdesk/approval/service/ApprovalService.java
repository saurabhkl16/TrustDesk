
package com.airtribe.trustdesk.approval.service;

import com.airtribe.trustdesk.approval.dto.ApprovalRequest;
import com.airtribe.trustdesk.approval.dto.ApprovalResponse;
import com.airtribe.trustdesk.approval.entity.Approval;
import com.airtribe.trustdesk.approval.repository.ApprovalRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.airtribe.trustdesk.approval.dto.ApprovalReviewRequest;
import java.time.LocalDateTime;
import com.airtribe.trustdesk.toolaction.service.ToolActionService;

import java.util.List;

@Service
public class ApprovalService {

    private final ApprovalRepository approvalRepository;
    private final ToolActionService toolActionService;

    public ApprovalService(
            ApprovalRepository approvalRepository,
            ToolActionService toolActionService) {
        this.approvalRepository = approvalRepository;
        this.toolActionService = toolActionService;
    }

    public List<ApprovalResponse> getAllApprovals() {
        return approvalRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public ApprovalResponse getApprovalById(Long id) {
        Approval approval = approvalRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Approval not found with ID: " + id));

        return mapToResponse(approval);
    }

    public List<ApprovalResponse> getApprovalsByStatus(String status) {
        return approvalRepository.findByStatusIgnoreCase(status)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public ApprovalResponse createApproval(ApprovalRequest request) {

        String idempotencyKey =
                request.ticketId() + ":" + request.actionType();

        // Return existing approval if this action was already requested
        Approval existingApproval = approvalRepository
                .findByIdempotencyKey(idempotencyKey)
                .orElse(null);

        if (existingApproval != null) {
            return mapToResponse(existingApproval);
        }

        Approval approval = new Approval();

        approval.setTicketId(request.ticketId());
        approval.setIdempotencyKey(idempotencyKey);
        approval.setActionType(request.actionType());
        approval.setReason(request.reason());
        approval.setRequestedBy(request.requestedBy());
        approval.setStatus("PENDING");

        Approval savedApproval = approvalRepository.save(approval);

        return mapToResponse(savedApproval);
    }

    private ApprovalResponse mapToResponse(Approval approval) {
        return new ApprovalResponse(
                approval.getId(),
                approval.getTicketId(),
                approval.getActionType(),
                approval.getReason(),
                approval.getStatus(),
                approval.getRequestedBy(),
                approval.getReviewedBy(),
                approval.getCreatedAt(),
                approval.getReviewedAt()
        );
    }

    @Transactional
    public ApprovalResponse approveApproval(Long id, ApprovalReviewRequest request) {

        Approval approval = getPendingApproval(id);

        approval.setStatus("APPROVED");
        approval.setReviewedBy(request.reviewedBy());
        approval.setReviewedAt(LocalDateTime.now());

        Approval savedApproval = approvalRepository.save(approval);

        if ("start_refund_review".equalsIgnoreCase(savedApproval.getActionType())) {
            toolActionService.executeApprovedRefundReview(savedApproval);
        }

        return mapToResponse(savedApproval);
    }

    @Transactional
    public ApprovalResponse rejectApproval(Long id, ApprovalReviewRequest request) {
        Approval approval = getPendingApproval(id);

        approval.setStatus("REJECTED");
        approval.setReviewedBy(request.reviewedBy());
        approval.setReviewedAt(LocalDateTime.now());

        return mapToResponse(approvalRepository.save(approval));
    }

    private Approval getPendingApproval(Long id) {
        Approval approval = approvalRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Approval not found with ID: " + id));

        if (!"PENDING".equalsIgnoreCase(approval.getStatus())) {
            throw new IllegalStateException(
                    "Only pending approvals can be reviewed."
            );
        }

        return approval;
    }
}
