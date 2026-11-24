package com.sit.ticket.mgmt.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;

/**
 * Ticket history object can be either created or deleted but cannot be updated
 */
@Entity
@Table(name = "TICKET_HISTORY")
public class TicketHistoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // CREATED, APPROVED, REJECTED, ASSIGNED, RESOLVED, CLOSED, REOPENED
    @Column(name = "ACTION", nullable = false, length = 30)
    private String action;

    // Stores Employee ID (ideal for microservices where Employee is in user-authentication-service)
    @Column(name = "ACTION_BY", nullable = false)
    private Long actionBy;

    // Maps to PostgreSQL TIMESTAMPTZ so same-day status changes stay ordered chronologically
    @Column(name = "ACTION_DATE", nullable = false, updatable = false)
    private Instant actionDate;

    @Column(name = "COMMENTS", columnDefinition = "TEXT")
    private String comments;

    // Owning side of the bidirectional relationship
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "TICKET_ID_FK", nullable = false, referencedColumnName = "TICKET_ID")
    private TicketEntity ticket;

    public TicketHistoryEntity() {
    }

    public TicketHistoryEntity(String action, Long actionBy, String comments) {
        this.action = action;
        this.actionBy = actionBy;
        this.comments = comments;
        this.actionDate = Instant.now();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public Long getActionBy() {
        return actionBy;
    }

    public void setActionBy(Long actionBy) {
        this.actionBy = actionBy;
    }

    public Instant getActionDate() {
        return actionDate;
    }

    public void setActionDate(Instant actionDate) {
        this.actionDate = actionDate;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public TicketEntity getTicket() {
        return ticket;
    }

    // Package-private or public setter used by TicketEntity.addHistory(...)
    public void setTicket(TicketEntity ticket) {
        this.ticket = ticket;
    }

    // Safe equals & hashCode so multiple unsaved history items can exist in a Set
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TicketHistoryEntity that)) {
            return false;
        }
        return id != null && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}

