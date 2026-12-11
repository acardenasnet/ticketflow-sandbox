package com.ticketflow.service;

import com.ticketflow.domain.Priority;
import com.ticketflow.domain.Status;
import com.ticketflow.domain.Ticket;
import com.ticketflow.domain.TicketFlowException;
import com.ticketflow.domain.TicketFlowException.Kind;
import com.ticketflow.repository.TicketRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TicketService {

    private final TicketRepository repository;
    private final Clock clock;

    public TicketService(TicketRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public List<Ticket> list() {
        return repository.findAll();
    }

    public Ticket get(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new TicketFlowException(Kind.NOT_FOUND, "Ticket " + id + " does not exist"));
    }

    public List<Ticket> search(String text) {
        return repository.search(text);
    }

    public Ticket create(String title, String description, Priority priority) {
        if (title == null || title.isBlank()) {
            throw new TicketFlowException(Kind.VALIDATION, "Title is required");
        }
        var ticket = new Ticket(null, title.trim(), description, Status.OPEN, priority, null, Instant.now(clock), null);
        return repository.insert(ticket);
    }

    public Ticket assign(long id, String assignee) {
        if (assignee == null || assignee.isBlank()) {
            throw new TicketFlowException(Kind.VALIDATION, "Assignee is required");
        }
        Ticket ticket = get(id);
        if (ticket.status() == Status.CLOSED) {
            throw new TicketFlowException(Kind.INVALID_TRANSITION, "A closed ticket cannot be assigned");
        }
        Ticket updated = ticket.withAssignee(assignee.trim());
        if (updated.status() == Status.OPEN) {
            updated = updated.withStatus(Status.IN_PROGRESS, null);
        }
        return repository.update(updated);
    }

    public Ticket resolve(long id) {
        Ticket ticket = get(id);
        if (ticket.status() == Status.RESOLVED || ticket.status() == Status.CLOSED) {
            throw new TicketFlowException(Kind.INVALID_TRANSITION, "The ticket is already resolved or closed");
        }
        return repository.update(ticket.withStatus(Status.RESOLVED, Instant.now(clock)));
    }

    public Ticket close(long id) {
        Ticket ticket = get(id);
        if (ticket.status() != Status.RESOLVED) {
            throw new TicketFlowException(Kind.INVALID_TRANSITION, "Only a resolved ticket can be closed");
        }
        return repository.update(ticket.withStatus(Status.CLOSED, ticket.resolvedAt()));
    }
}
