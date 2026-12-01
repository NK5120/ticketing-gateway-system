package com.sit.ticket.mgmt.controller;

import java.net.URI;
import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.sit.common.lib.enums.TicketPriorityEnum;
import com.sit.common.lib.enums.TicketStatusEnum;
import com.sit.common.models.ApiResponse;
import com.sit.common.models.TicketVO;
import com.sit.common.mq.models.TicketEvent;
import com.sit.ticket.mgmt.mq.TicketEventProducer;
import com.sit.ticket.mgmt.service.TicketService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/ticket/mgmt")
public class TicketController {

	private final TicketService ticketService;
	private final TicketEventProducer ticketEventProducer;

	public TicketController(TicketService ticketService, TicketEventProducer ticketEventProducer) {
		this.ticketService = ticketService;
		this.ticketEventProducer = ticketEventProducer;
	}

	// *************************************************************************************************
	// ************************************* CRUD Endpoints *******************************************
	// *************************************************************************************************
	
	@PostMapping("/create-ticket")
	public ResponseEntity<ApiResponse<TicketVO>> createTicket(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@Valid @RequestBody TicketVO ticketVO) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}

		TicketVO created = ticketService.createTicket(ticketVO);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.getId())
				.toUri();
		
		ticketEventProducer.publishTicketEvent(new TicketEvent(created.getId(), created.getTitle(), created.getStatus().toString(), 
				created.getAssignee(), TicketStatusEnum.OPEN.toString(), Instant.now()));

		return ResponseEntity.created(location).body(new ApiResponse<TicketVO>(HttpStatus.CREATED.toString(), "Ticket created successfully.", created));
	}

	@GetMapping("/{ticketId}")
	public ResponseEntity<ApiResponse<TicketVO>> getTicketById(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@PathVariable Long ticketId) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
		
		TicketVO ticketVO = ticketService.getTicketById(ticketId);

		return ResponseEntity.ok(new ApiResponse<TicketVO>("SUCCESS", "Ticket found with id: " + ticketId, ticketVO));
	}

	@GetMapping("/tickets")
	public ResponseEntity<ApiResponse<TicketVO>> getAllTickets(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles
			) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
		
		List<TicketVO> tickets = ticketService.getAllTickets();
		
		return ResponseEntity.ok(new ApiResponse<TicketVO>("SUCCESS", "Ticket(s) found.", tickets));
	}

	@PutMapping("/{ticketId}")
	public ResponseEntity<ApiResponse<TicketVO>> updateTicket(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@PathVariable Long ticketId, @Valid @RequestBody TicketVO ticketVO) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
		
		TicketVO updatedTicketVO = ticketService.updateTicket(ticketId, ticketVO);

		return ResponseEntity.ok(new ApiResponse<TicketVO>("SUCCESS", "Ticket updated successfully.", updatedTicketVO));
	}

	@DeleteMapping("/{ticketId}")
	public ResponseEntity<ApiResponse<TicketVO>> deleteTicket(@PathVariable Long ticketId) {
		ticketService.deleteTicket(ticketId);
//		return ResponseEntity.noContent().build();
		
		return ResponseEntity.ok(new ApiResponse<TicketVO>("SUCCESS", "Ticket deleted successfully."));
	}

	// *************************************************************************************************
	// ****************************** Support Team Endpoints *******************************************
	// *************************************************************************************************
	
	@PatchMapping("/{ticketId}/assign")
	public ResponseEntity<ApiResponse<TicketVO>> assignTicket(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@PathVariable Long ticketId, @RequestParam Long assigneeId) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
		
		TicketVO assignedTicket = ticketService.assignTicket(ticketId, assigneeId);
		
		ticketEventProducer.publishTicketEvent(new TicketEvent(assignedTicket.getId(), assignedTicket.getTitle(), assignedTicket.getStatus().toString(), 
				assignedTicket.getAssignee(), TicketStatusEnum.ASSIGNED.toString(), Instant.now()));
		
		return ResponseEntity.ok(new ApiResponse<TicketVO>("SUCCESS", "Ticket assigned successfully.", assignedTicket));
	}

	@PatchMapping("/{ticketId}/status")
	public ResponseEntity<ApiResponse<TicketVO>> updateTicketStatus(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@PathVariable Long ticketId,
			@RequestParam TicketStatusEnum status, @RequestParam(required = false) String remarks) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
		
		TicketVO ticketVO = ticketService.updateTicketStatus(ticketId, status, remarks);
		
		ticketEventProducer.publishTicketEvent(new TicketEvent(ticketVO.getId(), ticketVO.getTitle(), ticketVO.getStatus().toString(), 
				ticketVO.getAssignee(), status.getDisplayName(), Instant.now()));
		
		return ResponseEntity.ok(new ApiResponse<TicketVO>("SUCCESS", "Ticket status updated successfully.", ticketVO));
	}

	@PatchMapping("/{ticketId}/priority")
	public ResponseEntity<ApiResponse<TicketVO>> updateTicketPriority(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@PathVariable Long ticketId, @RequestParam TicketPriorityEnum priority) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
		
		TicketVO ticketVO = ticketService.updateTicketPriority(ticketId, priority);
		
		ticketEventProducer.publishTicketEvent(new TicketEvent(ticketVO.getId(), ticketVO.getTitle(), ticketVO.getStatus().toString(), 
				ticketVO.getAssignee(), "Priority updated to: "+ ticketVO.getPriority().getDisplayName(), Instant.now()));
		
		return ResponseEntity.ok(new ApiResponse<TicketVO>("SUCCESS", "Ticket priority updated successfully.", ticketVO));
	}

	@PostMapping("/{ticketId}/reopen")
	public ResponseEntity<ApiResponse<TicketVO>> reopenTicket(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@PathVariable Long ticketId, @RequestParam String reason) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
		
		TicketVO reopenedTicket = ticketService.reopenTicket(ticketId, reason);
		
		ticketEventProducer.publishTicketEvent(new TicketEvent(reopenedTicket.getId(), reopenedTicket.getTitle(), reopenedTicket.getStatus().toString(), 
				reopenedTicket.getAssignee(), reason, Instant.now()));
		
		return ResponseEntity.ok(new ApiResponse<TicketVO>("SUCCESS", "Ticket reopened successfully.", reopenedTicket));
	}

	// *************************************************************************************************
	// ************************************ Search Endpoints *******************************************
	// *************************************************************************************************
	
	@GetMapping("/requester/{employeeId}")
	public ResponseEntity<ApiResponse<TicketVO>> getTicketsByRequester(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@PathVariable Long employeeId) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
		
		List<TicketVO> tickets = ticketService.getTicketsByRequester(employeeId);
		
		String message = (tickets != null && !tickets.isEmpty()) ? "Ticket(s) found." : "Ticket(s) not found.";
		
		return ResponseEntity.ok(new ApiResponse<TicketVO>("SUCCESS", message, tickets));
	}

	@GetMapping("/assignee/{agentId}")
	public ResponseEntity<ApiResponse<TicketVO>> getTicketsByAssignee(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@PathVariable Long agentId) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
		
		List<TicketVO> tickets = ticketService.getTicketsByAssignee(agentId);
		
		String message = (tickets != null && !tickets.isEmpty()) ? "Ticket(s) found." : "Ticket(s) not found.";
		
		return ResponseEntity.ok(new ApiResponse<TicketVO>("SUCCESS", message, tickets));
	}

	@GetMapping("/status")
	public ResponseEntity<ApiResponse<TicketVO>> getTicketsByStatus(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@RequestParam(required = true) TicketStatusEnum status) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
		
		List<TicketVO> tickets = ticketService.getTicketsByStatusAndPriority(status, null);
		
		String message = (tickets != null && !tickets.isEmpty()) ? "Ticket(s) found." : "Ticket(s) not found.";
		
		return ResponseEntity.ok(new ApiResponse<TicketVO>("SUCCESS", message, tickets));
	}

	@GetMapping("/priority")
	public ResponseEntity<ApiResponse<TicketVO>> getTicketsByPriority(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@RequestParam(required = true) TicketPriorityEnum priority) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
		
		List<TicketVO> tickets = ticketService.getTicketsByStatusAndPriority(null, priority);
		
		String message = (tickets != null && !tickets.isEmpty()) ? "Ticket(s) found." : "Ticket(s) not found.";
		
		return ResponseEntity.ok(new ApiResponse<TicketVO>("SUCCESS", message, tickets));
	}

	@GetMapping("/status-n-priority")
	public ResponseEntity<ApiResponse<TicketVO>> getTicketsByStatusAndPriority(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@RequestParam(required = true) TicketStatusEnum status,
			@RequestParam(required = true) TicketPriorityEnum priority) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
		
		List<TicketVO> tickets = ticketService.getTicketsByStatusAndPriority(status, priority);
		
		String message = (tickets != null && !tickets.isEmpty()) ? "Ticket(s) found." : "Ticket(s) not found.";
		
		return ResponseEntity.ok(new ApiResponse<TicketVO>("SUCCESS", message, tickets));
	}
	
}
