package com.sit.common.models;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import com.sit.common.lib.enums.TicketPriorityEnum;
import com.sit.common.lib.enums.TicketStatusEnum;

public class TicketVO implements Comparable<TicketVO> {
	
	private Long id;
	private String title;
	private String description;
	private Long createdBy; //Employee ID
	private Long assignee; // Employee ID
	private TicketPriorityEnum priority; // LOW, MEDIUM, HIGH
	private TicketStatusEnum status; // OPEN, PENDING_APPROVAL, APPROVED, REJECTED, ASSIGNED, RESOLVED, CLOSED, REOPENED
	private LocalDate creationDate; // (Date)
	private String category;
	private String fileAttachmentPath;
	private Set<TicketHistoryVO> history =new HashSet<>();

	public TicketVO() {
	}

	public TicketVO(Long id, String title, String description, Long createdBy, Long assignee, TicketPriorityEnum priority,
			TicketStatusEnum status, LocalDate creationDate, String category, String fileAttachmentPath,
			Set<TicketHistoryVO> history) {
		this.id = id;
		this.title = title;
		this.description = description;
		this.createdBy = createdBy;
		this.assignee = assignee;
		this.priority = priority;
		this.status = status;
		this.creationDate = creationDate == null ? LocalDate.now() : creationDate;
		this.category = category;
		this.fileAttachmentPath = fileAttachmentPath;
		this.history = history;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Long getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(Long createdBy) {
		this.createdBy = createdBy;
	}

	public Long getAssignee() {
		return assignee;
	}

	public void setAssignee(Long assignee) {
		this.assignee = assignee;
	}

	public TicketPriorityEnum getPriority() {
		return priority;
	}

	public void setPriority(TicketPriorityEnum priority) {
		this.priority = priority;
	}

	public TicketStatusEnum getStatus() {
		return status;
	}

	public void setStatus(TicketStatusEnum status) {
		this.status = status;
	}

	public LocalDate getCreationDate() {
		return creationDate;
	}

	public void setCreationDate(LocalDate creationDate) {
		this.creationDate = creationDate;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public String getFileAttachmentPath() {
		return fileAttachmentPath;
	}

	public void setFileAttachmentPath(String fileAttachmentPath) {
		this.fileAttachmentPath = fileAttachmentPath;
	}

	public Set<TicketHistoryVO> getHistory() {
		return history;
	}

	public void setHistory(Set<TicketHistoryVO> history) {
		this.history = history;
	}

	@Override
	public String toString() {
		return "TicketVO [id=" + id + ", title=" + title + ", description=" + description + ", createdBy="
				+ createdBy + ", assignee=" + assignee + ", priority=" + priority + ", status=" + status
				+ ", creationDate=" + creationDate + ", category=" + category + ", fileAttachmentPath="
				+ fileAttachmentPath + "]";
	}

	@Override
	public int compareTo(TicketVO ticketVO) {
		if(ticketVO == null) {
			return 0;
		}
		
		return this.creationDate.compareTo(ticketVO.getCreationDate());
	}
	
}
