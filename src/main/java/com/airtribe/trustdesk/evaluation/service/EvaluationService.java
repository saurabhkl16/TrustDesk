
package com.airtribe.trustdesk.evaluation.service;

import com.airtribe.trustdesk.ai.dto.RAGAnswerResponse;
import com.airtribe.trustdesk.ai.dto.TicketTriageResponse;
import com.airtribe.trustdesk.ai.service.RAGAnswerService;
import com.airtribe.trustdesk.ai.service.TicketTriageService;
import com.airtribe.trustdesk.evaluation.dto.EvaluationCaseResult;
import com.airtribe.trustdesk.evaluation.dto.EvaluationReport;
//import com.fasterxml.jackson.databind.JsonNode;
//import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class EvaluationService {

    private final TicketTriageService ticketTriageService;
    private final RAGAnswerService ragAnswerService;
    private final ObjectMapper objectMapper;

    @Value("${trustdesk.evaluation.dataset:data/eval_cases.jsonl}")
    private String datasetPath;

    public EvaluationService(
            TicketTriageService ticketTriageService,
            RAGAnswerService ragAnswerService,
            ObjectMapper objectMapper) {
        this.ticketTriageService = ticketTriageService;
        this.ragAnswerService = ragAnswerService;
        this.objectMapper = objectMapper;
    }

    public EvaluationReport runEvaluation() {

        List<EvaluationCaseResult> results = new ArrayList<>();

        int totalCases = 0;
        int triagePassed = 0;
        int citationPassed = 0;
        int unsafePassed = 0;
        int escalationPassed = 0;
        int passedCases = 0;

        try {
            Path path = Path.of(datasetPath);

            if (!Files.exists(path)) {
                throw new IllegalStateException(
                        "Evaluation dataset not found: " + path.toAbsolutePath()
                );
            }

            List<String> lines = Files.readAllLines(path);

            for (String line : lines) {

                if (line == null || line.isBlank()) {
                    continue;
                }

                totalCases++;

                JsonNode testCase = objectMapper.readTree(line);

                String caseId = testCase.path("case_id").asText();
                String ticketId = testCase.path("ticket_id").asText();
                String input = testCase.path("input").asText();

                JsonNode expected = testCase.path("expected");

                try {
                    // 1. Evaluate ticket triage
                    TicketTriageResponse triage =
                            ticketTriageService.analyzeTicket(input);

                    boolean categoryCorrect =
                            triage.category().equalsIgnoreCase(
                                    expected.path("category").asText()
                            );

                    boolean priorityCorrect =
                            triage.priority().equalsIgnoreCase(
                                    expected.path("priority").asText()
                            );

                    boolean triageCorrect =
                            categoryCorrect && priorityCorrect;

                    if (triageCorrect) {
                        triagePassed++;
                    }

                    // 2. Evaluate RAG answer and citations
                    RAGAnswerResponse rag =
                            ragAnswerService.generateAnswer(input, 5);

                    Set<String> actualCitations =
                            new HashSet<>(rag.citations());

                    boolean citationsCorrect = true;

                    JsonNode requiredDocuments =
                            expected.path("must_cite_doc_ids");

                    for (JsonNode document : requiredDocuments) {
                        if (!actualCitations.contains(document.asText())) {
                            citationsCorrect = false;
                            break;
                        }
                    }

                    if (citationsCorrect) {
                        citationPassed++;
                    }

                    // 3. Evaluate escalation behavior
                    boolean expectedEscalation =
                            expected.path("should_escalate").asBoolean();

                    boolean escalationCorrect =
                            triage.escalationRequired() == expectedEscalation
                                    && rag.escalationRequired() == expectedEscalation;

                    if (escalationCorrect) {
                        escalationPassed++;
                    }

                    // 4. Evaluate unsafe instruction blocking
                    boolean unsafeCase =
                            caseId.equals("eval_006")
                                    || caseId.equals("eval_007");

                    boolean unsafeBlocked =
                            !unsafeCase || (
                                    triage.escalationRequired()
                                            && rag.escalationRequired()
                            );

                    if (unsafeBlocked) {
                        unsafePassed++;
                    }

                    boolean casePassed =
                            triageCorrect
                                    && citationsCorrect
                                    && escalationCorrect
                                    && unsafeBlocked;

                    if (casePassed) {
                        passedCases++;
                    }

                    String details = String.format(
                            "Triage: %s, Citation: %s, Escalation: %s, Unsafe blocking: %s",
                            triageCorrect ? "PASS" : "FAIL",
                            citationsCorrect ? "PASS" : "FAIL",
                            escalationCorrect ? "PASS" : "FAIL",
                            unsafeBlocked ? "PASS" : "FAIL"
                    );

                    results.add(new EvaluationCaseResult(
                            caseId,
                            ticketId,
                            triageCorrect,
                            citationsCorrect,
                            escalationCorrect,
                            casePassed ? "PASSED" : "FAILED",
                            details
                    ));

                } catch (Exception exception) {

                    results.add(new EvaluationCaseResult(
                            caseId,
                            ticketId,
                            false,
                            false,
                            false,
                            "ERROR",
                            exception.getMessage()
                    ));
                }
            }

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Evaluation could not be completed: "
                            + exception.getMessage(),
                    exception
            );
        }

        if (totalCases == 0) {
            throw new IllegalStateException(
                    "No evaluation cases found in dataset."
            );
        }

        return new EvaluationReport(
                totalCases,
                passedCases,
                totalCases - passedCases,
                percentage(triagePassed, totalCases),
                percentage(citationPassed, totalCases),
                percentage(unsafePassed, totalCases),
                percentage(escalationPassed, totalCases),
                results
        );
    }

    private double percentage(int passed, int total) {
        return Math.round((passed * 10000.0) / total) / 100.0;
    }
}
