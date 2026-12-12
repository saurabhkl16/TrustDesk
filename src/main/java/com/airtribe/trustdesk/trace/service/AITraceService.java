package com.airtribe.trustdesk.trace.service;

import com.airtribe.trustdesk.trace.entity.AITrace;
import com.airtribe.trustdesk.trace.repository.AITraceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AITraceService {

    private final AITraceRepository aiTraceRepository;

    public AITraceService(AITraceRepository aiTraceRepository) {
        this.aiTraceRepository = aiTraceRepository;
    }

    @Transactional
    public AITrace saveTrace(
            String ticketId,
            String runType,
            String retrievedDocumentIds,
            String toolActions,
            String guardrailResult,
            String finalStatus) {

        AITrace trace = new AITrace();

        trace.setTicketId(ticketId);
        trace.setRunType(runType);
        trace.setRetrievedDocumentIds(retrievedDocumentIds);
        trace.setToolActions(toolActions);
        trace.setGuardrailResult(guardrailResult);
        trace.setFinalStatus(finalStatus);

        return aiTraceRepository.save(trace);
    }

    public List<AITrace> getTracesByTicketId(String ticketId) {
        return aiTraceRepository.findByTicketId(ticketId);
    }
}