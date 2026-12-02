
package com.airtribe.trustdesk.ai.controller;

import com.airtribe.trustdesk.ai.dto.EvaluationResult;
import com.airtribe.trustdesk.ai.service.EvaluationRunnerService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai/evaluation")
public class EvaluationController {

    private final EvaluationRunnerService evaluationRunnerService;

    public EvaluationController(
            EvaluationRunnerService evaluationRunnerService) {
        this.evaluationRunnerService = evaluationRunnerService;
    }

    @PostMapping("/run")
    public List<EvaluationResult> runEvaluations() {

        return evaluationRunnerService.runAllEvaluations();
    }
}
