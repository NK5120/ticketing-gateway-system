package com.sit.ticket.mgmt.repos;

import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sit.ticket.mgmt.entity.TicketHistoryEntity;

public interface TicketHistoryMgmtRepository extends JpaRepository<TicketHistoryEntity, Long> {

	// Chronological audit trail for a specific ticket (oldest to newest)
    Set<TicketHistoryEntity> findByTicketIdOrderByActionDateAsc(Long ticketId);

    // Reverse chronological order (newest updates first)
    Set<TicketHistoryEntity> findByTicketIdOrderByActionDateDesc(Long ticketId);

    // Filter specific actions on a ticket (e.g., all "COMMENTED" or "REJECTED" entries)
    Set<TicketHistoryEntity> findByTicketIdAndActionIgnoreCaseOrderByActionDateAsc(Long ticketId, String action);

    // Audit all actions performed by a specific employee across all tickets
    Set<TicketHistoryEntity> findByActionByOrderByActionDateDesc(Long actionBy);
    
}
