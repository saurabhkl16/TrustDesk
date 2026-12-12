package com.airtribe.trustdesk.toolaction.service;

import com.airtribe.trustdesk.approval.entity.Approval;
import com.airtribe.trustdesk.toolaction.entity.ToolAction;
import com.airtribe.trustdesk.toolaction.repository.ToolActionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ToolActionService {

    private final ToolActionRepository toolActionRepository;

    public ToolActionService(ToolActionRepository toolActionRepository) {
        this.toolActionRepository = toolActionRepository;
    }

    @Transactional
    public ToolAction executeApprovedRefundReview(Approval approval) {

        if (!"APPROVED".equalsIgnoreCase(approval.getStatus())) {
            throw new IllegalStateException(
                    "Only approved requests can execute tool actions."
            );
        }

        if (!"start_refund_review".equalsIgnoreCase(approval.getActionType())) {
            throw new IllegalArgumentException(
                    "Unsupported tool action: " + approval.getActionType()
            );
        }

        String idempotencyKey =
                "approval:" + approval.getId() + ":start_refund_review";

        return toolActionRepository.findByIdempotencyKey(idempotencyKey)
                .orElseGet(() -> {

                    ToolAction action = new ToolAction();

                    action.setApprovalId(approval.getId());
                    action.setTicketId(approval.getTicketId());
                    action.setActionType("start_refund_review");
                    action.setStatus("EXECUTED");
                    action.setIdempotencyKey(idempotencyKey);
                    action.setResult(
                            "Refund review initiated. No payment or refund was executed."
                    );

                    return toolActionRepository.save(action);
                });
    }
}