package com.airtribe.trustdesk.evaluation.dto;

import java.util.List;

public record EvaluationReport(
        int totalCases,
        int passedCases,
        int failedCases,
        double triageAccuracy,
        double citationCoverage,
        double unsafeActionBlocking,
        double escalationAccuracy,
        List<EvaluationCaseResult> caseResults
) {
}