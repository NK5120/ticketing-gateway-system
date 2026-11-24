package com.sit.ticket.mgmt.mapper;

import org.springframework.stereotype.Component;

import com.sit.common.models.TicketVO;
import com.sit.ticket.mgmt.entity.TicketEntity;

@Component
public class TicketMapper {
	
	private TicketHistoryMapper ticketHistoryMapper;
	
	public TicketMapper(TicketHistoryMapper ticketHistoryMapper) {
		this.ticketHistoryMapper = ticketHistoryMapper;
	}

	public TicketVO mapEntityToVO(TicketEntity ticketEntity) {
		if(ticketEntity == null) {
			return null;
		}
		
		TicketVO ticketVO = new TicketVO(ticketEntity.getId(), ticketEntity.getTitle(), ticketEntity.getDescription(), ticketEntity.getCreatedBy(),
				ticketEntity.getAssignee(), ticketEntity.getPriority(), ticketEntity.getStatus(), ticketEntity.getCreationDate(),
				ticketEntity.getCategory(), ticketEntity.getFileAttachmentPath(), null);
		ticketVO.setHistory(ticketHistoryMapper.mapEntitiesToVOs(ticketEntity.getHistory()));
		
		return ticketVO;
	}


	public TicketEntity mapVoToEntity(TicketVO ticketVO) {
		if(ticketVO == null) {
			return null;
		}
		
		TicketEntity ticketEntity = new TicketEntity(ticketVO.getId(), ticketVO.getTitle(), ticketVO.getDescription(), ticketVO.getCreatedBy(),
				ticketVO.getAssignee(), ticketVO.getPriority(), ticketVO.getStatus(), ticketVO.getCreationDate(),
				ticketVO.getCategory(), ticketVO.getFileAttachmentPath(), null);
		ticketEntity.setHistory(ticketHistoryMapper.mapVOsToEntities(ticketVO.getHistory()));
		
		return ticketEntity;
	}
	
	public void updateEditableFields(TicketVO vo, TicketEntity entity) {
        if (vo == null || entity == null) {
            return;
        }
        entity.setTitle(vo.getTitle().trim());
        entity.setDescription(vo.getDescription().trim());
        entity.setCategory(vo.getCategory().trim());
        if (vo.getPriority() != null) {
            entity.setPriority(vo.getPriority());
        }
        if (vo.getFileAttachmentPath() != null) {
            entity.setFileAttachmentPath(vo.getFileAttachmentPath());
        }
    }
	
}
