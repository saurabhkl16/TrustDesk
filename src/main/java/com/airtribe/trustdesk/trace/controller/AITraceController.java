package com.airtribe.trustdesk.trace.controller;

import com.airtribe.trustdesk.trace.entity.AITrace;
import com.airtribe.trustdesk.trace.service.AITraceService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/traces")
public class AITraceController {

    private final AITraceService aiTraceService;

    public AITraceController(AITraceService aiTraceService) {
        this.aiTraceService = aiTraceService;
    }

    @GetMapping("/ticket/{ticketId}")
    public List<AITrace> getTracesByTicketId(
            @PathVariable String ticketId) {

        return aiTraceService.getTracesByTicketId(ticketId);
    }
}