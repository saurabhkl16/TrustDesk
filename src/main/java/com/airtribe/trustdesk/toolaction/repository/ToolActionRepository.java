package com.airtribe.trustdesk.toolaction.repository;

import com.airtribe.trustdesk.toolaction.entity.ToolAction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ToolActionRepository extends JpaRepository<ToolAction, Long> {

    Optional<ToolAction> findByIdempotencyKey(String idempotencyKey);

    Optional<ToolAction> findByApprovalId(Long approvalId);
}