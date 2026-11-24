package com.sit.ticket.mgmt.service.impl;

import java.time.Instant;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sit.common.models.TicketHistoryVO;
import com.sit.ticket.mgmt.entity.TicketEntity;
import com.sit.ticket.mgmt.entity.TicketHistoryEntity;
import com.sit.ticket.mgmt.exception.BadRequestException;
import com.sit.ticket.mgmt.exception.ResourceNotFoundException;
import com.sit.ticket.mgmt.mapper.TicketHistoryMapper;
import com.sit.ticket.mgmt.repos.TicketHistoryMgmtRepository;
import com.sit.ticket.mgmt.repos.TicketRepository;
import com.sit.ticket.mgmt.service.TicketHistoryService;

@Service
@Transactional(readOnly = true)
public class TicketHistoryServiceImpl implements TicketHistoryService {

    private static final Set<String> ALLOWED_ACTIONS = Set.of(
            "CREATED", "APPROVED", "REJECTED", "ASSIGNED", "RESOLVED", "CLOSED", "REOPENED", "COMMENTED"
    );

    private final TicketHistoryMgmtRepository historyRepository;
    private final TicketRepository ticketRepository;
    private final TicketHistoryMapper historyMapper;

    public TicketHistoryServiceImpl(TicketHistoryMgmtRepository historyRepository,
                                    TicketRepository ticketRepository,
                                    TicketHistoryMapper historyMapper) {
        this.historyRepository = historyRepository;
        this.ticketRepository = ticketRepository;
        this.historyMapper = historyMapper;
    }

    @Override
    @Transactional
    public TicketHistoryVO addCommentToTicket(Long ticketId, TicketHistoryVO historyVO) {
        TicketEntity ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));

        TicketHistoryEntity entry = new TicketHistoryEntity();
        entry.setTicket(ticket);
        entry.setAction("COMMENTED");
        entry.setActionBy(historyVO.getActionBy());
        entry.setActionDate(Instant.now());
        entry.setComments(historyVO.getComments().trim());

        TicketHistoryEntity saved = historyRepository.save(entry);
        return historyMapper.mapEntityToVO(saved);
    }

    @Override
    public List<TicketHistoryVO> getHistoryByTicketId(Long ticketId) {
        if (!ticketRepository.existsById(ticketId)) {
            throw new ResourceNotFoundException("Ticket not found with id: " + ticketId);
        }

        return historyRepository.findByTicketIdOrderByActionDateAsc(ticketId)
                .stream()
                .map(historyMapper::mapEntityToVO)
                .toList();
    }

    @Override
    public TicketHistoryVO getHistoryById(Long historyId) {
        TicketHistoryEntity entry = historyRepository.findById(historyId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket history not found with id: " + historyId));
        return historyMapper.mapEntityToVO(entry);
    }

    @Override
    public List<TicketHistoryVO> getHistoryByTicketIdAndAction(Long ticketId, String action) {
        if (!ticketRepository.existsById(ticketId)) {
            throw new ResourceNotFoundException("Ticket not found with id: " + ticketId);
        }

        String normalizedAction = normalizeAndValidateAction(action);

        return historyRepository.findByTicketIdAndActionIgnoreCaseOrderByActionDateAsc(ticketId, normalizedAction)
                .stream()
                .map(historyMapper::mapEntityToVO)
                .toList();
    }

    @Override
    public List<TicketHistoryVO> getHistoryByEmployee(Long actionBy) {
        if (actionBy == null) {
            throw new BadRequestException("Employee ID (actionBy) is required.");
        }

        return historyRepository.findByActionByOrderByActionDateDesc(actionBy)
                .stream()
                .map(historyMapper::mapEntityToVO)
                .toList();
    }

    @Override
    @Transactional
    public void logTicketAction(TicketEntity ticket, String action, Long actionBy, String comments) {
        String normalizedAction = normalizeAndValidateAction(action);

        TicketHistoryEntity history = new TicketHistoryEntity();
        history.setTicket(ticket);
        history.setAction(normalizedAction);
        history.setActionBy(actionBy);
        history.setActionDate(Instant.now());
        history.setComments(comments);

        historyRepository.save(history);
    }

    // --- Helper Methods ---

    private String normalizeAndValidateAction(String action) {
        if (action == null || action.isBlank()) {
            throw new BadRequestException("Action type is required.");
        }
        String upper = action.trim().toUpperCase();
        if (!ALLOWED_ACTIONS.contains(upper)) {
            throw new BadRequestException("Invalid ticket action: " + action + ". Allowed values: " + ALLOWED_ACTIONS);
        }
        return upper;
    }
}

