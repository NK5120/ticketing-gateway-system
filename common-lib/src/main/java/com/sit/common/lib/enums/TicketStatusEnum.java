package com.sit.common.lib.enums;

import java.util.Set;

public enum TicketStatusEnum {

    OPEN("Open"),
    PENDING_APPROVAL("Pending Approval"),
    APPROVED("Approved"),
    REJECTED("Rejected"),
    ASSIGNED("Assigned"),
    RESOLVED("Resolved"),
    CLOSED("Closed"),
    REOPENED("Reopened"),
    COMMENTED("Commented");

    private final String displayName;

    TicketStatusEnum(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Checks if the ticket is in a final state where active work has stopped.
     */
    public boolean isTerminal() {
        return this == CLOSED || this == REJECTED;
    }

    /**
     * Enforces valid workflow transitions so tickets cannot skip required steps.
     */
    public boolean canTransitionTo(TicketStatusEnum nextStatus) {
        if (nextStatus == null || this == nextStatus) {
            return false;
        }

        return switch (this) {
            case OPEN -> Set.of(PENDING_APPROVAL, ASSIGNED, CLOSED).contains(nextStatus);
            case PENDING_APPROVAL -> Set.of(APPROVED, REJECTED).contains(nextStatus);
            case APPROVED -> Set.of(ASSIGNED, CLOSED).contains(nextStatus);
            case REJECTED -> Set.of(REOPENED, CLOSED).contains(nextStatus);
            case ASSIGNED -> Set.of(RESOLVED, PENDING_APPROVAL, COMMENTED).contains(nextStatus);
            case RESOLVED -> Set.of(CLOSED, REOPENED).contains(nextStatus);
            case CLOSED -> Set.of(REOPENED).contains(nextStatus);
            case REOPENED -> Set.of(ASSIGNED, PENDING_APPROVAL, CLOSED).contains(nextStatus);
            case COMMENTED -> Set.of(COMMENTED).contains(nextStatus);
        };
    }
    
}

