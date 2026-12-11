package com.ticketflow.api;

import com.ticketflow.domain.Priority;
import com.ticketflow.domain.Ticket;
import com.ticketflow.service.SlaService;
import com.ticketflow.service.TicketService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService tickets;
    private final SlaService sla;

    public TicketController(TicketService tickets, SlaService sla) {
        this.tickets = tickets;
        this.sla = sla;
    }

    public record CreateTicketRequest(@NotBlank String title, String description, @NotNull Priority priority) {}

    public record AssignRequest(@NotBlank String assignee) {}

    public record TicketResponse(
            long id, String title, String description, String status, String priority,
            String assignee, Instant createdAt, Instant resolvedAt, Instant slaDueAt, boolean slaBreached) {}

    @GetMapping
    public List<TicketResponse> list(@RequestParam(required = false) String q) {
        List<Ticket> result = (q == null || q.isBlank()) ? tickets.list() : tickets.search(q);
        return result.stream().map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    public TicketResponse get(@PathVariable long id) {
        return toResponse(tickets.get(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TicketResponse create(@Valid @RequestBody CreateTicketRequest req) {
        return toResponse(tickets.create(req.title(), req.description(), req.priority()));
    }

    @PostMapping("/{id}/assign")
    public TicketResponse assign(@PathVariable long id, @Valid @RequestBody AssignRequest req) {
        return toResponse(tickets.assign(id, req.assignee()));
    }

    @PostMapping("/{id}/resolve")
    public TicketResponse resolve(@PathVariable long id) {
        return toResponse(tickets.resolve(id));
    }

    @PostMapping("/{id}/close")
    public TicketResponse close(@PathVariable long id) {
        return toResponse(tickets.close(id));
    }

    private TicketResponse toResponse(Ticket t) {
        return new TicketResponse(
                t.id(), t.title(), t.description(), t.status().name(), t.priority().name(),
                t.assignee(), t.createdAt(), t.resolvedAt(), sla.dueAt(t), sla.isBreached(t));
    }
}
