package com.sit.ticket.mgmt.repos;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sit.common.lib.enums.TicketPriorityEnum;
import com.sit.common.lib.enums.TicketStatusEnum;
import com.sit.ticket.mgmt.entity.TicketEntity;

public interface TicketRepository extends JpaRepository<TicketEntity, Long>{
	
	List<TicketEntity> findByCreatedByOrderByCreationDateDesc(Long createdBy);

    List<TicketEntity> findByAssigneeOrderByCreationDateDesc(Long assignee);

    List<TicketEntity> findByStatusAndPriorityOrderByCreationDateDesc(
            TicketStatusEnum status, TicketPriorityEnum priority);

    List<TicketEntity> findByStatusOrderByCreationDateDesc(TicketStatusEnum status);

    List<TicketEntity> findByPriorityOrderByCreationDateDesc(TicketPriorityEnum priority);
    
}
