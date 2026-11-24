package com.sit.common.models;

import java.time.Instant;

public class TicketHistoryVO implements Comparable<TicketHistoryVO> {
	
	private Long id;
    private String action;// CREATED, APPROVED, REJECTED, ASSIGNED, RESOLVED, CLOSED, REOPENED
    private Long actionBy; // Employee ID
    private Instant actionDate;
    private String comments;
    private Long ticketId;

    protected TicketHistoryVO() {}

    public TicketHistoryVO(String action, Long actionBy, String comments, Long ticketId) {
        this.action = action;
        this.actionBy = actionBy;
        this.comments = comments;
        this.actionDate = Instant.now();
        this.ticketId = ticketId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

	public Long getTicketId() {
		return ticketId;
	}

	public void setTicketId(Long ticketId) {
		this.ticketId = ticketId;
	}

	@Override
	public int compareTo(TicketHistoryVO ticketHistoryVO) {
		if(ticketHistoryVO == null) {
			return 0;
		}
		
		return this.actionDate.compareTo(ticketHistoryVO.getActionDate());
	}
    
}
