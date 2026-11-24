package com.sit.ticket.mgmt.mapper;

import java.util.HashSet;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.sit.common.models.TicketHistoryVO;
import com.sit.ticket.mgmt.entity.TicketEntity;
import com.sit.ticket.mgmt.entity.TicketHistoryEntity;

@Component
public class TicketHistoryMapper {

	public TicketHistoryVO mapEntityToVO(TicketHistoryEntity ticketHistoryEntity) {
		if(ticketHistoryEntity == null) {
			return null;
		}
		
		TicketHistoryVO ticketHistoryVO = new TicketHistoryVO(ticketHistoryEntity.getAction(), 
				ticketHistoryEntity.getActionBy(), ticketHistoryEntity.getComments(), null);
		
		if(ticketHistoryEntity.getTicket() != null) {
			ticketHistoryVO.setTicketId(ticketHistoryEntity.getTicket().getId());
		}
		
		return ticketHistoryVO;
	}

	public TicketHistoryEntity mapVoToEntity(TicketHistoryVO ticketHistoryVO) {
		if(ticketHistoryVO == null) {
			return null;
		}
		
		TicketHistoryEntity ticketHistoryEntity = new TicketHistoryEntity(ticketHistoryVO.getAction(), 
				ticketHistoryVO.getActionBy(), ticketHistoryVO.getComments());
		ticketHistoryEntity.setTicket(new TicketEntity(ticketHistoryVO.getTicketId(), null, null, null, null, null, null, null, null, null, null));
		
		return ticketHistoryEntity;
	}

	public Set<TicketHistoryVO> mapEntitiesToVOs(Set<TicketHistoryEntity> ticketHistoryEntitiesSet) {
		if(ticketHistoryEntitiesSet == null || ticketHistoryEntitiesSet.isEmpty()) {
			return null;
		}
		
		Set<TicketHistoryVO> ticketHistoryVoSet = new HashSet<>(ticketHistoryEntitiesSet.size());
		
		for(TicketHistoryEntity ticketHistoryEntity : ticketHistoryEntitiesSet) {
			ticketHistoryVoSet.add(mapEntityToVO(ticketHistoryEntity));
		}
		
		return ticketHistoryVoSet;
	}

	public Set<TicketHistoryEntity> mapVOsToEntities(Set<TicketHistoryVO> ticketHistoryVOsSet) {
		if(ticketHistoryVOsSet == null || ticketHistoryVOsSet.isEmpty()) {
			return null;
		}
		
		Set<TicketHistoryEntity> ticketHistoryEntities = new HashSet<>(ticketHistoryVOsSet.size());
		
		for(TicketHistoryVO ticketHistoryVO : ticketHistoryVOsSet) {
			ticketHistoryEntities.add(mapVoToEntity(ticketHistoryVO));
		}
		
		return ticketHistoryEntities;
	}
	
}
