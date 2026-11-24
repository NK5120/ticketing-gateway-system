package com.sit.ticket.mgmt.service;

import java.util.List;

import com.sit.common.lib.enums.TicketPriorityEnum;
import com.sit.common.lib.enums.TicketStatusEnum;
import com.sit.common.models.TicketVO;

public interface TicketService {

	// CRUD operations
	TicketVO createTicket(TicketVO ticketVO);
	TicketVO getTicketById(Long ticketId);
	List<TicketVO> getAllTickets();
	TicketVO updateTicket(Long ticketId, TicketVO ticketVO);
	void deleteTicket(Long ticketId);
	
	// Support team operations
	TicketVO assignTicket(Long ticketId, Long assigneeId);
	TicketVO updateTicketStatus(Long ticketId, TicketStatusEnum newStatus, String remarks);
	TicketVO updateTicketPriority(Long ticketId, TicketPriorityEnum priority);
	TicketVO reopenTicket(Long ticketId, String reason);
	
	// Search operations
	List<TicketVO> getTicketsByRequester(Long employeeId);
	List<TicketVO> getTicketsByAssignee(Long agentId);
	List<TicketVO> getTicketsByStatusAndPriority(TicketStatusEnum status, TicketPriorityEnum priority);
	
}
