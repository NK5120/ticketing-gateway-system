package com.sit.ticket.mgmt.service;

import java.util.List;

import com.sit.common.models.TicketHistoryVO;
import com.sit.ticket.mgmt.entity.TicketEntity;

public interface TicketHistoryService {

	// --- Public REST Operations ---

    /**
     * Appends a user/agent comment to an existing ticket without changing its status.
     */
    TicketHistoryVO addCommentToTicket(Long ticketId, TicketHistoryVO historyVO);

    /**
     * Retrieves the full chronological timeline for a ticket.
     */
    List<TicketHistoryVO> getHistoryByTicketId(Long ticketId);

    /**
     * Retrieves a single history entry by its primary key.
     */
    TicketHistoryVO getHistoryById(Long historyId);

    /**
     * Filters a ticket's history by action type (e.g., CREATED, APPROVED, REJECTED, ASSIGNED, RESOLVED, CLOSED, REOPENED).
     */
    List<TicketHistoryVO> getHistoryByTicketIdAndAction(Long ticketId, String action);

    /**
     * Retrieves all ticket actions performed by a specific employee ID.
     */
    List<TicketHistoryVO> getHistoryByEmployee(Long actionBy);

    // --- Internal System Operation (Called by TicketServiceImpl) ---

    /**
     * Records an immutable audit entry whenever a ticket lifecycle action occurs.
     */
    void logTicketAction(TicketEntity ticket, String action, Long actionBy, String comments);
    
}
