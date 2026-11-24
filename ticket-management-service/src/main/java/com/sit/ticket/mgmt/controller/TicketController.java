package com.sit.ticket.mgmt.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.sit.common.lib.enums.TicketPriorityEnum;
import com.sit.common.lib.enums.TicketStatusEnum;
import com.sit.common.models.TicketVO;
import com.sit.ticket.mgmt.service.TicketService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/ticket/mgmt")
public class TicketController {

	private final TicketService ticketService;

	public TicketController(TicketService ticketService) {
		this.ticketService = ticketService;
	}

	// *************************************************************************************************
	// ************************************* CRUD Endpoints *******************************************
	// *************************************************************************************************
	
	@PostMapping("/create-ticket")
	public ResponseEntity<TicketVO> createTicket(@Valid @RequestBody TicketVO ticketVO) {
		TicketVO created = ticketService.createTicket(ticketVO);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.getId())
				.toUri();
		return ResponseEntity.created(location).body(created);
	}

	@GetMapping("/{ticketId}")
	public ResponseEntity<TicketVO> getTicketById(@PathVariable Long ticketId) {
		return ResponseEntity.ok(ticketService.getTicketById(ticketId));
	}

	@GetMapping("/tickets")
	public ResponseEntity<List<TicketVO>> getAllTickets() {
		return ResponseEntity.ok(ticketService.getAllTickets());
	}

	@PutMapping("/{ticketId}")
	public ResponseEntity<TicketVO> updateTicket(@PathVariable Long ticketId, @Valid @RequestBody TicketVO ticketVO) {

		return ResponseEntity.ok(ticketService.updateTicket(ticketId, ticketVO));
	}

	@DeleteMapping("/{ticketId}")
	public ResponseEntity<Void> deleteTicket(@PathVariable Long ticketId) {
		ticketService.deleteTicket(ticketId);
		return ResponseEntity.noContent().build();
	}

	// *************************************************************************************************
	// ****************************** Support Team Endpoints *******************************************
	// *************************************************************************************************
	
	@PatchMapping("/{ticketId}/assign")
	public ResponseEntity<TicketVO> assignTicket(@PathVariable Long ticketId, @RequestParam Long assigneeId) {
		return ResponseEntity.ok(ticketService.assignTicket(ticketId, assigneeId));
	}

	@PatchMapping("/{ticketId}/status")
	public ResponseEntity<TicketVO> updateTicketStatus(@PathVariable Long ticketId,
			@RequestParam TicketStatusEnum status, @RequestParam(required = false) String remarks) {
		return ResponseEntity.ok(ticketService.updateTicketStatus(ticketId, status, remarks));
	}

	@PatchMapping("/{ticketId}/priority")
	public ResponseEntity<TicketVO> updateTicketPriority(@PathVariable Long ticketId,
			@RequestParam TicketPriorityEnum priority) {
		return ResponseEntity.ok(ticketService.updateTicketPriority(ticketId, priority));
	}

	@PostMapping("/{ticketId}/reopen")
	public ResponseEntity<TicketVO> reopenTicket(@PathVariable Long ticketId, @RequestParam String reason) {
		return ResponseEntity.ok(ticketService.reopenTicket(ticketId, reason));
	}

	// *************************************************************************************************
	// ************************************ Search Endpoints *******************************************
	// *************************************************************************************************
	
	@GetMapping("/requester/{employeeId}")
	public ResponseEntity<List<TicketVO>> getTicketsByRequester(@PathVariable Long employeeId) {
		return ResponseEntity.ok(ticketService.getTicketsByRequester(employeeId));
	}

	@GetMapping("/assignee/{agentId}")
	public ResponseEntity<List<TicketVO>> getTicketsByAssignee(@PathVariable Long agentId) {
		return ResponseEntity.ok(ticketService.getTicketsByAssignee(agentId));
	}

	@GetMapping("/status")
	public ResponseEntity<List<TicketVO>> getTicketsByStatus(
			@RequestParam(required = true) TicketStatusEnum status) {
		return ResponseEntity.ok(ticketService.getTicketsByStatusAndPriority(status, null));
	}

	@GetMapping("/priority")
	public ResponseEntity<List<TicketVO>> getTicketsByPriority(
			@RequestParam(required = true) TicketPriorityEnum priority) {
		return ResponseEntity.ok(ticketService.getTicketsByStatusAndPriority(null, priority));
	}

	@GetMapping("/status-n-priority")
	public ResponseEntity<List<TicketVO>> getTicketsByStatusAndPriority(
			@RequestParam(required = true) TicketStatusEnum status,
			@RequestParam(required = true) TicketPriorityEnum priority) {
		return ResponseEntity.ok(ticketService.getTicketsByStatusAndPriority(status, priority));
	}
	
}
