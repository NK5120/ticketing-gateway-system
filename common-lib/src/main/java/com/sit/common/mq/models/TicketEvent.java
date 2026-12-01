package com.sit.common.mq.models;

import java.io.Serializable;
import java.time.Instant;

public record TicketEvent(
        Long ticketId,
        String title,
        String status,
        Long assignedTo,
        String eventType,   // e.g., "TICKET_CREATED", "TICKET_UPDATED"
        Instant createdTimestamp
) implements Serializable {}
