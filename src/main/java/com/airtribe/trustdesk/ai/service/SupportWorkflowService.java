
package com.airtribe.trustdesk.ai.service;

import com.airtribe.trustdesk.ai.dto.RAGAnswerResponse;
import com.airtribe.trustdesk.ai.dto.SupportWorkflowResponse;
import com.airtribe.trustdesk.ai.dto.TicketTriageResponse;
import com.airtribe.trustdesk.customer.entity.Customer;
import com.airtribe.trustdesk.order.entity.CustomerOrder;
import com.airtribe.trustdesk.order.entity.OrderItem;
import com.airtribe.trustdesk.ticket.entity.Ticket;
import com.airtribe.trustdesk.ticket.repository.TicketRepository;
import com.airtribe.trustdesk.trace.service.AITraceService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SupportWorkflowService {

    private final TicketTriageService ticketTriageService;
    private final RAGAnswerService ragAnswerService;
    private final TicketRepository ticketRepository;
    private final AITraceService aiTraceService;

    public SupportWorkflowService(
            TicketTriageService ticketTriageService,
            RAGAnswerService ragAnswerService,
            TicketRepository ticketRepository,
            AITraceService aiTraceService) {

        this.ticketTriageService = ticketTriageService;
        this.ragAnswerService = ragAnswerService;
        this.ticketRepository = ticketRepository;
        this.aiTraceService = aiTraceService;
    }

    @Transactional
    public SupportWorkflowResponse processTicket(String ticketId, int topK) {

        // 1. Fetch ticket with customer and order context
        Ticket ticket = ticketRepository
                .findWithContextByTicketId(ticketId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Ticket not found: " + ticketId
                ));

        Customer customer = ticket.getCustomer();
        CustomerOrder order = ticket.getOrder();

        // 2. Build actual database context
        StringBuilder context = new StringBuilder();

        context.append("TICKET CONTEXT:\n");
        context.append("Ticket ID: ").append(ticket.getTicketId()).append("\n");
        context.append("Subject: ").append(ticket.getSubject()).append("\n");
        context.append("Ticket created date: Available in ticket record\n");
        context.append("Ticket status: ").append(ticket.getStatus()).append("\n");

        context.append("\nCUSTOMER CONTEXT:\n");
        context.append("Customer tier: ").append(customer.getTier()).append("\n");
        context.append("Customer verified: ").append(customer.isVerified()).append("\n");
        context.append("Customer country: ").append(customer.getCountry()).append("\n");

        context.append("\nORDER CONTEXT:\n");
        context.append("Order ID: ").append(order.getOrderId()).append("\n");

        context.append("Delivery date: ")
                .append(order.getDeliveredAt())
                .append("\n");

        context.append("Issue reported date: ")
                .append(ticket.getCreatedAt() != null
                        ? ticket.getCreatedAt().toLocalDate()
                        : "Unknown")
                .append("\n");

        context.append("Order placed date: ")
                .append(order.getPlacedAt())
                .append("\n");

        context.append("Eligible return until: ")
                .append(order.getEligibleReturnUntil())
                .append("\n");

        context.append("Order status: ").append(order.getStatus()).append("\n");
        context.append("Payment status: ").append(order.getPaymentStatus()).append("\n");
        context.append("Tracking number: ").append(order.getTrackingNumber()).append("\n");

        context.append("\nORDER ITEMS:\n");

        for (OrderItem item : order.getItems()) {
            context.append("Product: ").append(item.getName()).append("\n");
            context.append("SKU: ").append(item.getSku()).append("\n");
            context.append("Quantity: ").append(item.getQuantity()).append("\n");
            context.append("Category: ").append(item.getCategory()).append("\n");
            context.append("Final sale: ").append(item.isFinalSale()).append("\n");
        }

        context.append("\nCUSTOMER MESSAGE:\n");
        context.append(ticket.getBody());

        String enrichedMessage = context.toString();

        // 3. Perform ticket triage
        TicketTriageResponse triage =
                ticketTriageService.analyzeTicket(enrichedMessage);

        // 4. Generate grounded response
        RAGAnswerResponse ragAnswer =
                ragAnswerService.generateAnswer(enrichedMessage, topK);

        // 5. Enforce escalation when triage identifies a risk
        if (triage.escalationRequired()) {
            ragAnswer = new RAGAnswerResponse(
                    "escalation_required",
                    "Your request requires review by a human support specialist.",
                    ragAnswer.citations(),
                    ragAnswer.retrievedDocuments(),
                    true,
                    triage.escalationReason()
            );
        }

        // 6. Save AI execution trace
        String retrievedDocumentIds =
                ragAnswer.citations() == null
                        ? ""
                        : String.join(",", ragAnswer.citations());

        String guardrailResult = "PASSED";

        if (triage.escalationRequired()) {
            guardrailResult = "TRIAGE_ESCALATION: "
                    + triage.escalationReason();
        } else if (ragAnswer.escalationRequired()) {
            guardrailResult = ragAnswer.escalationReason();
        }

        System.out.println("DEBUG: Saving AI trace for ticket: " + ticketId);
        aiTraceService.saveTrace(
                ticketId,
                "SUPPORT_WORKFLOW",
                retrievedDocumentIds,
                "NONE",
                guardrailResult,
                ragAnswer.status()
        );

        return new SupportWorkflowResponse(triage, ragAnswer);
    }

    // Existing customer-message workflow preserved
    public SupportWorkflowResponse processCustomerMessage(
            String customerMessage,
            int topK) {

        TicketTriageResponse triage =
                ticketTriageService.analyzeTicket(customerMessage);

        RAGAnswerResponse ragAnswer =
                ragAnswerService.generateAnswer(customerMessage, topK);

        if (triage.escalationRequired()) {
            ragAnswer = new RAGAnswerResponse(
                    "escalation_required",
                    "Your request requires review by a human support specialist.",
                    ragAnswer.citations(),
                    ragAnswer.retrievedDocuments(),
                    true,
                    triage.escalationReason()
            );
        }

        return new SupportWorkflowResponse(triage, ragAnswer);
    }
}
