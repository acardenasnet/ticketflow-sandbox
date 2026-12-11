package com.ticketflow.domain;

import java.time.Instant;

public record Ticket(
        Long id,
        String title,
        String description,
        Status status,
        Priority priority,
        String assignee,
        Instant createdAt,
        Instant resolvedAt) {

    public Ticket withStatus(Status newStatus, Instant newResolvedAt) {
        return new Ticket(id, title, description, newStatus, priority, assignee, createdAt, newResolvedAt);
    }

    public Ticket withAssignee(String newAssignee) {
        return new Ticket(id, title, description, status, priority, newAssignee, createdAt, resolvedAt);
    }
}
