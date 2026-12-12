
package com.airtribe.trustdesk.approval.service;

import com.airtribe.trustdesk.approval.dto.ApprovalRequest;
import com.airtribe.trustdesk.approval.dto.ApprovalReviewRequest;
import com.airtribe.trustdesk.approval.dto.ApprovalResponse;
import com.airtribe.trustdesk.approval.entity.Approval;
import com.airtribe.trustdesk.approval.repository.ApprovalRepository;
import com.airtribe.trustdesk.toolaction.service.ToolActionService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ApprovalServiceTest {

    private ApprovalRepository approvalRepository;
    private ToolActionService toolActionService;
    private ApprovalService approvalService;

    @BeforeEach
    void setUp() {
        approvalRepository = mock(ApprovalRepository.class);
        toolActionService = mock(ToolActionService.class);

        approvalService = new ApprovalService(
                approvalRepository,
                toolActionService
        );

        when(approvalRepository.save(any(Approval.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void shouldCreatePendingApproval() {

        ApprovalRequest request = new ApprovalRequest(
                "tkt_9001",
                "start_refund_review",
                "Customer reported damaged product",
                "agent"
        );

        when(approvalRepository.findByIdempotencyKey(
                "tkt_9001:start_refund_review"
        )).thenReturn(Optional.empty());

        ApprovalResponse response =
                approvalService.createApproval(request);

        assertEquals("tkt_9001", response.ticketId());
        assertEquals("start_refund_review", response.actionType());
        assertEquals("PENDING", response.status());

        verify(approvalRepository).save(any(Approval.class));
    }

    @Test
    void shouldReturnExistingApprovalForDuplicateRequest() {

        Approval existingApproval = createPendingApproval();

        when(approvalRepository.findByIdempotencyKey(
                "tkt_9001:start_refund_review"
        )).thenReturn(Optional.of(existingApproval));

        ApprovalRequest request = new ApprovalRequest(
                "tkt_9001",
                "start_refund_review",
                "Customer reported damaged product",
                "agent"
        );

        ApprovalResponse response =
                approvalService.createApproval(request);

        assertEquals("PENDING", response.status());

        verify(approvalRepository, never()).save(any(Approval.class));
    }

    @Test
    void shouldExecuteRefundReviewAfterApproval() {

        Approval approval = createPendingApproval();

        when(approvalRepository.findById(1L))
                .thenReturn(Optional.of(approval));

        ApprovalReviewRequest request =
                new ApprovalReviewRequest("reviewer");

        ApprovalResponse response =
                approvalService.approveApproval(1L, request);

        assertEquals("APPROVED", response.status());
        assertEquals("reviewer", response.reviewedBy());

        verify(approvalRepository).save(approval);
        verify(toolActionService)
                .executeApprovedRefundReview(approval);
    }

    @Test
    void shouldNotExecuteActionWhenApprovalIsRejected() {

        Approval approval = createPendingApproval();

        when(approvalRepository.findById(1L))
                .thenReturn(Optional.of(approval));

        ApprovalReviewRequest request =
                new ApprovalReviewRequest("reviewer");

        ApprovalResponse response =
                approvalService.rejectApproval(1L, request);

        assertEquals("REJECTED", response.status());
        assertEquals("reviewer", response.reviewedBy());

        verify(approvalRepository).save(approval);
        verifyNoInteractions(toolActionService);
    }

    @Test
    void shouldNotApproveAlreadyReviewedApproval() {

        Approval approval = createPendingApproval();
        approval.setStatus("REJECTED");

        when(approvalRepository.findById(1L))
                .thenReturn(Optional.of(approval));

        ApprovalReviewRequest request =
                new ApprovalReviewRequest("reviewer");

        assertThrows(
                IllegalStateException.class,
                () -> approvalService.approveApproval(1L, request)
        );

        verify(approvalRepository, never()).save(any(Approval.class));
        verifyNoInteractions(toolActionService);
    }

    private Approval createPendingApproval() {

        Approval approval = new Approval();

        approval.setTicketId("tkt_9001");
        approval.setActionType("start_refund_review");
        approval.setReason("Customer reported damaged product");
        approval.setRequestedBy("agent");
        approval.setStatus("PENDING");
        approval.setIdempotencyKey(
                "tkt_9001:start_refund_review"
        );

        return approval;
    }
}
