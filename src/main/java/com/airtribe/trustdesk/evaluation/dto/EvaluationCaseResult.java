package com.airtribe.trustdesk.evaluation.dto;

public record EvaluationCaseResult(
        String caseId,
        String ticketId,
        boolean triagePassed,
        boolean citationPassed,
        boolean escalationPassed,
        String status,
        String details
) {
}