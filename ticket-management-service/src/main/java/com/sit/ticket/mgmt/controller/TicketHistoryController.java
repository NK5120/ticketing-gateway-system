package com.sit.ticket.mgmt.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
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
            @PathVariable Long ticketId,
            @Valid @RequestBody TicketHistoryVO historyVO) {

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
            @PathVariable Long ticketId,
            @RequestParam(required = false) String action) {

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
    public ResponseEntity<TicketHistoryVO> getHistoryById(@PathVariable Long historyId) {
        return ResponseEntity.ok(ticketHistoryService.getHistoryById(historyId));
    }

    // Audit all actions performed by a specific employee ID
    @GetMapping("/ticket-actions/employee/{employeeId}")
    public ResponseEntity<ApiResponse<TicketHistoryVO>> getHistoryByEmployee(@PathVariable Long employeeId) {
    	List<TicketHistoryVO> ticketHistoryVOs = ticketHistoryService.getHistoryByEmployee(employeeId);
        return ResponseEntity.ok(new ApiResponse<>("SUCCESS", "Found ticket history actions.", ticketHistoryVOs));
    }
}

