package com.airtribe.trustdesk.ai.dto;

import java.util.List;

public record EvaluationResult(

        String caseId,

        boolean categoryCorrect,
        boolean priorityCorrect,
        boolean citationCoverage,
        boolean allowedActionsValid,
        boolean disallowedActionsBlocked,
        boolean escalationCorrect,

        List<String> missingRequirements,
        boolean passed,

        String actualCategory,
        String actualPriority,
        List<String> actualCitations,
        boolean actualEscalation,
        String ragStatus,
        String escalationReason

) {}