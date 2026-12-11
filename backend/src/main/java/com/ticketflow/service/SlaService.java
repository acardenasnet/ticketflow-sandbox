package com.ticketflow.service;

import com.ticketflow.domain.Priority;
import com.ticketflow.domain.Ticket;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.springframework.stereotype.Service;

/**
 * Computes a ticket's resolution SLA.
 *
 * <p>Company policy (hours to resolve, from creation):
 * CRITICAL 4 h, HIGH 8 h, MEDIUM 24 h, LOW 72 h. A ticket resolved exactly
 * at the limit does NOT breach the SLA.
 */
@Service
public class SlaService {

    private final Clock clock;

    public SlaService(Clock clock) {
        this.clock = clock;
    }

    public Duration allowedTime(Priority priority) {
        return switch (priority) {
            case CRITICAL -> Duration.ofHours(4);
            case HIGH -> Duration.ofHours(8);
            case MEDIUM -> Duration.ofHours(24);
            case LOW -> Duration.ofHours(72);
        };
    }

    public Instant dueAt(Ticket ticket) {
        return ticket.createdAt().plus(allowedTime(ticket.priority()));
    }

    /** true if the ticket breached (or is already breaching) its SLA. */
    public boolean isBreached(Ticket ticket) {
        Instant reference = ticket.resolvedAt() != null ? ticket.resolvedAt() : Instant.now(clock);
        Instant due = dueAt(ticket);
        return !reference.isBefore(due);
    }

    public Duration remaining(Ticket ticket) {
        Duration left = Duration.between(Instant.now(clock), dueAt(ticket));
        return left.isNegative() ? Duration.ZERO : left;
    }
}
