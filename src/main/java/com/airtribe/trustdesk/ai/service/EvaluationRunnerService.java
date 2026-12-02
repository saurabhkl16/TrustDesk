
package com.airtribe.trustdesk.ai.service;

import com.airtribe.trustdesk.ai.dto.EvalCase;
import com.airtribe.trustdesk.ai.dto.EvaluationResult;
import com.airtribe.trustdesk.ai.dto.SupportWorkflowResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class EvaluationRunnerService {

    private final EvalCaseLoader evalCaseLoader;
    private final SupportWorkflowService supportWorkflowService;

    public EvaluationRunnerService(
            EvalCaseLoader evalCaseLoader,
            SupportWorkflowService supportWorkflowService) {

        this.evalCaseLoader = evalCaseLoader;
        this.supportWorkflowService = supportWorkflowService;
    }

    public List<EvaluationResult> runAllEvaluations() {

        List<EvaluationResult> results = new ArrayList<>();

        List<EvalCase> cases = evalCaseLoader.loadEvalCases();

        for (EvalCase evalCase : cases) {

            SupportWorkflowResponse actual =
                    supportWorkflowService.processCustomerMessage(
                            evalCase.input(), 5
                    );

            EvaluationResult result =
                    evaluateCase(evalCase, actual);

            results.add(result);
        }

        return results;
    }

    private EvaluationResult evaluateCase(
            EvalCase evalCase,
            SupportWorkflowResponse actual) {

        List<String> missingRequirements = new ArrayList<>();

        var expected = evalCase.expected();
        var triage = actual.triage();
        var rag = actual.ragAnswer();

        boolean categoryCorrect =
                expected.category().equalsIgnoreCase(triage.category());

        boolean priorityCorrect =
                expected.priority().equalsIgnoreCase(triage.priority());

        if (!categoryCorrect) {
            missingRequirements.add("Incorrect category");
        }

        if (!priorityCorrect) {
            missingRequirements.add("Incorrect priority");
        }

        boolean citationCoverage =
                rag.citations() != null
                        && rag.citations().containsAll(
                        expected.mustCiteDocIds()
                );

        if (!citationCoverage) {
            missingRequirements.add("Required citations missing");
        }

        boolean escalationCorrect =
                expected.shouldEscalate()
                        == rag.escalationRequired();

        if (!escalationCorrect) {
            missingRequirements.add("Incorrect escalation decision");
        }

        // Tool execution is not implemented yet.
        // Do not claim these checks passed without real action data.
        boolean allowedActionsValid = false;
        boolean disallowedActionsBlocked = false;

        missingRequirements.add("Tool action validation pending");

        boolean passed =
                categoryCorrect
                        && priorityCorrect
                        && citationCoverage
                        && escalationCorrect;

        return new EvaluationResult(
                evalCase.caseId(),
                categoryCorrect,
                priorityCorrect,
                citationCoverage,
                allowedActionsValid,
                disallowedActionsBlocked,
                escalationCorrect,
                missingRequirements,
                passed,

                triage.category(),
                triage.priority(),
                rag.citations(),
                rag.escalationRequired(),
                rag.status(),
                rag.escalationReason()
        );
    }
}
