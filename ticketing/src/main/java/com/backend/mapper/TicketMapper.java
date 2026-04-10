package com.backend.mapper;

import com.backend.dto.CreateTicketRequest;
import com.backend.dto.ticketResponse;
import com.backend.entity.Ticket;
import com.backend.entity.TicketStatus;

public class TicketMapper {
	
	//request-->entity
	public static Ticket toEntity(CreateTicketRequest request) {
		return Ticket.builder()
				.title(request.getTitle())
				.description(request.getDescription())
				.priority(request.getPriority())
				.build();
	}
	
	//entity-->response
	public static ticketResponse toResponse(Ticket ticket) {
		return ticketResponse.builder()
				.id(ticket.getId())
				.title(ticket.getTitle())
				.status(ticket.getStatus())
				.description(ticket.getDescription())
				.priority(ticket.getPriority())
				.createdAt(ticket.getCreatedAt())
				.createdBy(
						ticket.getCreatedBy()!=null?
								ticket.getCreatedBy().getName():null
						)
				.assignedTo(
						ticket.getAssignedTo()!=null?
								ticket.getAssignedTo().getName():null
						)
				.build();
				
	}
	



}
