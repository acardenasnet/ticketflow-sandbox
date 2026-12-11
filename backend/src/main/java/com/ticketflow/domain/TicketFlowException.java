package com.ticketflow.domain;

/** Domain error. Every business error must use this class, never RuntimeException. */
public class TicketFlowException extends RuntimeException {

    public enum Kind { NOT_FOUND, INVALID_TRANSITION, VALIDATION }

    private final Kind kind;

    public TicketFlowException(Kind kind, String message) {
        super(message);
        this.kind = kind;
    }

    public Kind kind() {
        return kind;
    }
}
