package com.sit.ticket.mgmt.service.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sit.common.lib.enums.TicketPriorityEnum;
import com.sit.common.lib.enums.TicketStatusEnum;
import com.sit.common.models.TicketVO;
import com.sit.ticket.mgmt.entity.TicketEntity;
import com.sit.ticket.mgmt.exception.BadRequestException;
import com.sit.ticket.mgmt.exception.ResourceNotFoundException;
import com.sit.ticket.mgmt.mapper.TicketMapper;
import com.sit.ticket.mgmt.repos.TicketRepository;
import com.sit.ticket.mgmt.service.TicketHistoryService;
import com.sit.ticket.mgmt.service.TicketService;

@Service
@Transactional(readOnly = true)
public class TicketServiceImpl implements TicketService {
	
	private final TicketRepository ticketRepository;
	private final TicketMapper ticketMapper;
	private final TicketHistoryService ticketHistoryService;

	public TicketServiceImpl(TicketRepository ticketRepository, TicketMapper ticketMapper,
			TicketHistoryService ticketHistoryService) {
		this.ticketRepository = ticketRepository;
		this.ticketMapper = ticketMapper;
		this.ticketHistoryService = ticketHistoryService;
	}

	// *************************************************************************************************
	// ************************************* CRUD Operations *******************************************
	// *************************************************************************************************
	
	@Override
	@Transactional
	public TicketVO createTicket(TicketVO ticketVO) {
		TicketEntity entity = ticketMapper.mapVoToEntity(ticketVO);
		if (entity.getCreationDate() == null) {
			entity.setCreationDate(LocalDate.now());
		}
		if (entity.getPriority() == null) {
			entity.setPriority(TicketPriorityEnum.LOW);
		}
		if (entity.getStatus() == null) {
			entity.setStatus(TicketStatusEnum.OPEN);
		}
		TicketEntity saved = ticketRepository.save(entity);
		ticketHistoryService.logTicketAction(saved, "CREATED", saved.getCreatedBy(),
				"Ticket created with priority " + saved.getPriority());

		// If an assignee was already provided during creation, log assignment
		if (saved.getAssignee() != null) {
			saved.setStatus(TicketStatusEnum.ASSIGNED);
			saved = ticketRepository.save(saved);
			ticketHistoryService.logTicketAction(saved, "ASSIGNED", saved.getCreatedBy(),
					"Assigned to employee ID: " + saved.getAssignee());
		}
		return ticketMapper.mapEntityToVO(saved);
	}

	@Override
	public TicketVO getTicketById(Long ticketId) {
		TicketEntity ticket = findTicketOrThrow(ticketId);
		return ticketMapper.mapEntityToVO(ticket);
	}

	@Override
	public List<TicketVO> getAllTickets() {
		return ticketRepository.findAll().stream().map(ticketMapper::mapEntityToVO).toList();
	}

	@Override
	@Transactional
	public TicketVO updateTicket(Long ticketId, TicketVO ticketVO) {
		TicketEntity existing = findTicketOrThrow(ticketId);
		if (existing.getStatus() == TicketStatusEnum.CLOSED) {
			throw new BadRequestException("Closed tickets cannot be updated. Reopen the ticket first.");
		}
		ticketMapper.updateEditableFields(ticketVO, existing);
		TicketEntity updated = ticketRepository.save(existing);
		ticketHistoryService.logTicketAction(updated, "COMMENTED", resolveActorId(updated), "Ticket details updated.");
		return ticketMapper.mapEntityToVO(updated);
	}

	@Override
	@Transactional
	public void deleteTicket(Long ticketId) {
		TicketEntity existing = findTicketOrThrow(ticketId);
		ticketRepository.delete(existing);
	}
	
	// *************************************************************************************************
	// ***************************** Support Team Operations *******************************************
	// *************************************************************************************************

	@Override
	@Transactional
	public TicketVO assignTicket(Long ticketId, Long assigneeId) {
		if (assigneeId == null) {
			throw new BadRequestException("Assignee ID must not be null.");
		}
		TicketEntity ticket = findTicketOrThrow(ticketId);
		if (ticket.getStatus() == TicketStatusEnum.CLOSED || ticket.getStatus() == TicketStatusEnum.REJECTED) {
			throw new BadRequestException("Cannot assign a ticket that is " + ticket.getStatus() + ".");
		}
		ticket.setAssignee(assigneeId);
		ticket.setStatus(TicketStatusEnum.ASSIGNED);
		TicketEntity saved = ticketRepository.save(ticket);
		ticketHistoryService.logTicketAction(saved, "ASSIGNED", assigneeId,
				"Ticket assigned to employee ID: " + assigneeId);
		return ticketMapper.mapEntityToVO(saved);
	}

	@Override
	@Transactional
	public TicketVO updateTicketStatus(Long ticketId, TicketStatusEnum newStatus, String remarks) {
		if (newStatus == null) {
			throw new BadRequestException("New ticket status is required.");
		}
		TicketEntity ticket = findTicketOrThrow(ticketId);
		TicketStatusEnum currentStatus = ticket.getStatus();
		if (currentStatus == TicketStatusEnum.CLOSED && newStatus != TicketStatusEnum.REOPENED) {
			throw new BadRequestException("A CLOSED ticket can only transition to REOPENED.");
		}
		if (newStatus == TicketStatusEnum.REJECTED && (remarks == null || remarks.isBlank())) {
			throw new BadRequestException("Remarks are required when rejecting a ticket.");
		}
		ticket.setStatus(newStatus);
		TicketEntity saved = ticketRepository.save(ticket);
		String historyAction = mapStatusToHistoryAction(newStatus);
		String commentText = (remarks != null && !remarks.isBlank()) ? remarks.trim()
				: "Status changed from " + currentStatus + " to " + newStatus;
		ticketHistoryService.logTicketAction(saved, historyAction, resolveActorId(saved), commentText);

		return ticketMapper.mapEntityToVO(saved);
	}

	@Override
	@Transactional
	public TicketVO updateTicketPriority(Long ticketId, TicketPriorityEnum priority) {
		if (priority == null) {
			throw new BadRequestException("Priority is required.");
		}
		TicketEntity ticket = findTicketOrThrow(ticketId);
		if (ticket.getStatus() == TicketStatusEnum.CLOSED) {
			throw new BadRequestException("Cannot change priority of a CLOSED ticket.");
		}
		TicketPriorityEnum oldPriority = ticket.getPriority();
		ticket.setPriority(priority);
		TicketEntity saved = ticketRepository.save(ticket);
		ticketHistoryService.logTicketAction(saved, "COMMENTED", resolveActorId(saved),
				"Priority changed from " + oldPriority + " to " + priority);
		return ticketMapper.mapEntityToVO(saved);
	}

	@Override
	@Transactional
	public TicketVO reopenTicket(Long ticketId, String reason) {
		if (reason == null || reason.isBlank()) {
			throw new BadRequestException("A reason is required to reopen a ticket.");
		}
		TicketEntity ticket = findTicketOrThrow(ticketId);
		if (ticket.getStatus() != TicketStatusEnum.RESOLVED && ticket.getStatus() != TicketStatusEnum.CLOSED
				&& ticket.getStatus() != TicketStatusEnum.REJECTED) {
			throw new BadRequestException("Only RESOLVED, CLOSED, or REJECTED tickets can be reopened.");
		}
		ticket.setStatus(TicketStatusEnum.REOPENED);
		TicketEntity saved = ticketRepository.save(ticket);
		ticketHistoryService.logTicketAction(saved, "REOPENED", saved.getCreatedBy(), reason.trim());
		return ticketMapper.mapEntityToVO(saved);
	}

	// *************************************************************************************************
	// *********************************** Search Operations *******************************************
	// *************************************************************************************************
	
	@Override
	public List<TicketVO> getTicketsByRequester(Long employeeId) {
		if (employeeId == null) {
			throw new BadRequestException("Requester employee ID is required.");
		}
		
		return ticketRepository.findByCreatedByOrderByCreationDateDesc(employeeId).stream()
				.map(ticketMapper::mapEntityToVO).toList();
	}

	@Override
	public List<TicketVO> getTicketsByAssignee(Long agentId) {
		if (agentId == null) {
			throw new BadRequestException("Assignee agent ID is required.");
		}
		
		return ticketRepository.findByAssigneeOrderByCreationDateDesc(agentId).stream()
				.map(ticketMapper::mapEntityToVO).toList();
	}

	@Override
	public List<TicketVO> getTicketsByStatusAndPriority(TicketStatusEnum status, TicketPriorityEnum priority) {
		List<TicketEntity> results;
		if (status != null && priority != null) {
			results = ticketRepository.findByStatusAndPriorityOrderByCreationDateDesc(status, priority);
		} else if (status != null) {
			results = ticketRepository.findByStatusOrderByCreationDateDesc(status);
		} else if (priority != null) {
			results = ticketRepository.findByPriorityOrderByCreationDateDesc(priority);
		} else {
			results = ticketRepository.findAll();
		}
		return results.stream().map(ticketMapper::mapEntityToVO).toList();
	}

	// --- Helper Methods ---
	private TicketEntity findTicketOrThrow(Long ticketId) {
		return ticketRepository.findById(ticketId)
				.orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));
	}

	private Long resolveActorId(TicketEntity ticket) {
		return ticket.getAssignee() != null ? ticket.getAssignee() : ticket.getCreatedBy();
	}

	private String mapStatusToHistoryAction(TicketStatusEnum status) {
		return switch (status) {
		case APPROVED -> "APPROVED";
		case REJECTED -> "REJECTED";
		case ASSIGNED -> "ASSIGNED";
		case RESOLVED -> "RESOLVED";
		case CLOSED -> "CLOSED";
		case REOPENED -> "REOPENED";
		default -> "COMMENTED"; // For OPEN or PENDING_APPROVAL
		};
	}
}
