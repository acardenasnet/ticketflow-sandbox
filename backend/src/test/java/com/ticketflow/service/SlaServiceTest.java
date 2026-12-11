package com.ticketflow.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.ticketflow.domain.Priority;
import com.ticketflow.domain.Status;
import com.ticketflow.domain.Ticket;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class SlaServiceTest {

    private static final Instant T0 = Instant.parse("2026-01-05T09:00:00Z");

    private final SlaService sla = new SlaService(Clock.fixed(T0.plus(Duration.ofHours(1)), ZoneOffset.UTC));

    private Ticket ticket(Priority p, Instant resolvedAt) {
        return new Ticket(1L, "t", null, resolvedAt == null ? Status.OPEN : Status.RESOLVED, p, null, T0, resolvedAt);
    }

    @Test
    void criticalTicketsHaveFourHours() {
        assertThat(sla.dueAt(ticket(Priority.CRITICAL, null))).isEqualTo(T0.plus(Duration.ofHours(4)));
    }

    @Test
    void openTicketWithinTimeIsNotBreached() {
        assertThat(sla.isBreached(ticket(Priority.CRITICAL, null))).isFalse();
    }

    @Test
    void ticketResolvedLateIsBreached() {
        assertThat(sla.isBreached(ticket(Priority.HIGH, T0.plus(Duration.ofHours(9))))).isTrue();
    }

    @Test
    void ticketResolvedExactlyAtTheLimitIsNotBreached() {
        assertThat(sla.isBreached(ticket(Priority.HIGH, T0.plus(Duration.ofHours(8))))).isFalse();
    }
}
