
package com.airtribe.trustdesk.approval.repository;

import com.airtribe.trustdesk.approval.entity.Approval;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApprovalRepository extends JpaRepository<Approval, Long> {

    List<Approval> findByStatusIgnoreCase(String status);

    List<Approval> findByTicketId(String ticketId);

    boolean existsByIdempotencyKey(String idempotencyKey);

    Optional<Approval> findByIdempotencyKey(String idempotencyKey);
}
