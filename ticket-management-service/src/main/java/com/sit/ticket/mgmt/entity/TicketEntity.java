package com.sit.ticket.mgmt.entity;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import com.sit.common.lib.enums.TicketPriorityEnum;
import com.sit.common.lib.enums.TicketStatusEnum;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "TICKET")
public class TicketEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "TICKET_ID")
	private Long id;
	
	@Column(name = "TITLE", nullable = false, length = 150)
	private String title;
	
	@Column(name = "DESCRIPTION", nullable = false, length = 1000)
	private String description;
	
	@Column(name = "CREATED_BY", nullable = false)
	private Long createdBy; //Employee
	
	@Column(name = "ASSIGNEE", nullable = true)
	private Long assignee; // Employee
	
	@Enumerated(EnumType.STRING)
	@Column(name = "PRIORITY", nullable = false, length = 20)
	private TicketPriorityEnum priority = TicketPriorityEnum.LOW; // LOW, MEDIUM, HIGH
	
	@Enumerated(EnumType.STRING)
	@Column(name = "TICKET_STATUS", nullable = false, length = 30)
	private TicketStatusEnum status = TicketStatusEnum.OPEN; // OPEN, PENDING_APPROVAL, APPROVED, REJECTED, ASSIGNED, RESOLVED, CLOSED, REOPENED
	
	@Column(name = "CREATION_DATE", nullable = false)
	private LocalDate creationDate; // (Date)
	
	@Column(name = "CATEGORY", nullable = false, length = 50)
	private String category;
	
	@Column(name = "FILE_ATTACHMENT_PATH", nullable = true, length = 250)
	private String fileAttachmentPath;
	
	@OneToMany(mappedBy = "ticket", orphanRemoval = true, fetch = FetchType.LAZY, cascade = CascadeType.ALL)
	private Set<TicketHistoryEntity> history =new HashSet<>();

	public TicketEntity() {
	}

	public TicketEntity(Long id, String title, String description, Long createdBy, Long assignee, TicketPriorityEnum priority,
			TicketStatusEnum status, LocalDate creationDate, String category, String fileAttachmentPath,
			Set<TicketHistoryEntity> history) {
		this.id = id;
		this.title = title;
		this.description = description;
		this.createdBy = createdBy;
		this.assignee = assignee;
		this.priority = priority;
		this.status = status;
		this.creationDate = creationDate;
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

	public Set<TicketHistoryEntity> getHistory() {
		return history;
	}

	public void setHistory(Set<TicketHistoryEntity> history) {
		this.history = history;
	}

	@Override
	public String toString() {
		return "TicketEntity [id=" + id + ", title=" + title + ", description=" + description + ", createdBy="
				+ createdBy + ", assignee=" + assignee + ", priority=" + priority + ", status=" + status
				+ ", creationDate=" + creationDate + ", category=" + category + ", fileAttachmentPath="
				+ fileAttachmentPath + "]";
	}
	
	@Override
	public boolean equals(Object o) {
	    if (this == o) {
	        return true;
	    }
	    if (!(o instanceof TicketEntity ticket)) {
	        return false;
	    }
	    return id != null && Objects.equals(id, ticket.id);
	}

	@Override
	public int hashCode() {
	    return getClass().hashCode();
	}


}
