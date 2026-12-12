
package com.airtribe.trustdesk.toolaction.service;

import com.airtribe.trustdesk.approval.entity.Approval;
import com.airtribe.trustdesk.toolaction.entity.ToolAction;
import com.airtribe.trustdesk.toolaction.repository.ToolActionRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ToolActionServiceTest {

    private ToolActionRepository toolActionRepository;
    private ToolActionService toolActionService;

    @BeforeEach
    void setUp() {
        toolActionRepository = mock(ToolActionRepository.class);
        toolActionService = new ToolActionService(toolActionRepository);
    }

    @Test
    void shouldExecuteApprovedRefundReview() {

        Approval approval = createApprovedApproval();

        when(toolActionRepository.findByIdempotencyKey(
                "approval:1:start_refund_review"
        )).thenReturn(Optional.empty());

        when(toolActionRepository.save(any(ToolAction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ToolAction result =
                toolActionService.executeApprovedRefundReview(approval);

        assertEquals("EXECUTED", result.getStatus());
        assertEquals("start_refund_review", result.getActionType());
        assertEquals("tkt_9001", result.getTicketId());
        assertEquals(1L, result.getApprovalId());

        verify(toolActionRepository).save(any(ToolAction.class));
    }

    @Test
    void shouldRejectExecutionForPendingApproval() {

        Approval approval = createApprovedApproval();
        approval.setStatus("PENDING");

        assertThrows(
                IllegalStateException.class,
                () -> toolActionService.executeApprovedRefundReview(approval)
        );

        verifyNoInteractions(toolActionRepository);
    }

    @Test
    void shouldRejectUnsupportedActionType() {

        Approval approval = createApprovedApproval();
        approval.setActionType("create_coupon");

        assertThrows(
                IllegalArgumentException.class,
                () -> toolActionService.executeApprovedRefundReview(approval)
        );

        verifyNoInteractions(toolActionRepository);
    }

    @Test
    void shouldReturnExistingActionForDuplicateExecution() {

        Approval approval = createApprovedApproval();

        ToolAction existingAction = new ToolAction();
        existingAction.setApprovalId(1L);
        existingAction.setTicketId("tkt_9001");
        existingAction.setActionType("start_refund_review");
        existingAction.setStatus("EXECUTED");
        existingAction.setIdempotencyKey(
                "approval:1:start_refund_review"
        );

        when(toolActionRepository.findByIdempotencyKey(
                "approval:1:start_refund_review"
        )).thenReturn(Optional.of(existingAction));

        ToolAction result =
                toolActionService.executeApprovedRefundReview(approval);

        assertSame(existingAction, result);

        verify(toolActionRepository, never()).save(any(ToolAction.class));
    }

    private Approval createApprovedApproval() {

        Approval approval = new Approval();

        approval.setId(1L);
        approval.setTicketId("tkt_9001");
        approval.setActionType("start_refund_review");
        approval.setStatus("APPROVED");

        return approval;
    }
}
