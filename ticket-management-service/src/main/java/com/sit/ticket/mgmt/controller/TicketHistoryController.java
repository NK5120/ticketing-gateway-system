package com.sit.ticket.mgmt.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.sit.common.models.ApiResponse;
import com.sit.common.models.TicketHistoryVO;
import com.sit.ticket.mgmt.service.TicketHistoryService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/ticket-history")
public class TicketHistoryController {

    private final TicketHistoryService ticketHistoryService;

    public TicketHistoryController(TicketHistoryService ticketHistoryService) {
        this.ticketHistoryService = ticketHistoryService;
    }

    // Post a new comment onto a ticket's history timeline
    @PostMapping("/add-comments/{ticketId}")
    public ResponseEntity<ApiResponse<TicketHistoryVO>> addCommentToTicket(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@PathVariable Long ticketId, @Valid @RequestBody TicketHistoryVO historyVO) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}

        TicketHistoryVO created = ticketHistoryService.addCommentToTicket(ticketId, historyVO);

        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/api/v1/ticket-history/{id}")
                .buildAndExpand(created.getId())
                .toUri();

        return ResponseEntity.created(location).body(new ApiResponse<>("SUCCESS", "Comments added successfully", created));
    }

    // Get full chronological history for a ticket (optionally filtered by action)
    @GetMapping("/ticket-comments/{ticketId}")
    public ResponseEntity<ApiResponse<TicketHistoryVO>> getTicketHistory(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@PathVariable Long ticketId, @RequestParam(required = false) String action) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}

    	List<TicketHistoryVO> ticketHistoryVOs = null;
        if (action != null && !action.isBlank()) {
        	ticketHistoryVOs = ticketHistoryService.getHistoryByTicketIdAndAction(ticketId, action);
            return ResponseEntity.ok(new ApiResponse<>("SUCCESS", "Found actions' history.", ticketHistoryVOs));
        }
        
        ticketHistoryVOs = ticketHistoryService.getHistoryByTicketId(ticketId);
        
        return ResponseEntity.ok(new ApiResponse<>("SUCCESS", "Found actions' history.", ticketHistoryVOs));
    }

    // Get a single history entry by its ID
    @GetMapping("/ticket-comment/{historyId}")
    public ResponseEntity<ApiResponse<TicketHistoryVO>> getHistoryById(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@PathVariable Long historyId) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
    	
		TicketHistoryVO ticketHistoryVO = ticketHistoryService.getHistoryById(historyId);
		
        return ResponseEntity.ok(new ApiResponse<TicketHistoryVO>("SUCCESS", "Found ticket history by Id: " + historyId, ticketHistoryVO));
    }

    // Audit all actions performed by a specific employee ID
    @GetMapping("/ticket-actions/employee/{employeeId}")
    public ResponseEntity<ApiResponse<TicketHistoryVO>> getHistoryByEmployee(
			@RequestHeader(value = "X-Auth-User", required = false) String authenticatedUser,
			@RequestHeader(value = "X-Auth-Roles", required = false) String userRoles,
			@PathVariable Long employeeId) {
		
		// Defensive check: ensures request was routed through api-gateway with a verified user
		if (authenticatedUser == null || authenticatedUser.isBlank()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing gateway identity header");
		}
    	
    	List<TicketHistoryVO> ticketHistoryVOs = ticketHistoryService.getHistoryByEmployee(employeeId);
    	
        return ResponseEntity.ok(new ApiResponse<TicketHistoryVO>("SUCCESS", "Found ticket history actions.", ticketHistoryVOs));
    }
}

