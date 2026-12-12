package com.airtribe.trustdesk.trace.repository;

import com.airtribe.trustdesk.trace.entity.AITrace;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AITraceRepository extends JpaRepository<AITrace, Long> {

    List<AITrace> findByTicketId(String ticketId);
}