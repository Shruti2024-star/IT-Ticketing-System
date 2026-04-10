package com.backend.service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.backend.dto.CreateTicketRequest;
import com.backend.dto.UpdatedStatusRequest;
import com.backend.dto.ticketResponse;
import com.backend.entity.Role;
import com.backend.entity.Ticket;
import com.backend.entity.TicketStatus;
import com.backend.entity.User;
import com.backend.exception.BadRequestException;
import com.backend.exception.NotFoundException;
import com.backend.exception.UnauthorizedException;
import com.backend.mapper.TicketMapper;
import com.backend.repository.AuthRepo;
import com.backend.repository.TicketRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TicketService {
	private final TicketRepo ticketRepo;
    private final AuthRepo userRepo;
	
    public ticketResponse createTicket(CreateTicketRequest request,String email) {
		User user=userRepo.findByEmail(email)
				.orElseThrow(() -> new NotFoundException("User not found with email"+ email));
		Ticket ticket=TicketMapper.toEntity(request);

		ticket.setCreatedAt(LocalDateTime.now());
		ticket.setCreatedBy(user);
		ticket.setStatus(TicketStatus.OPEN);
		ticketRepo.save(ticket);
		
		return TicketMapper.toResponse(ticket);
	}
	
	public ticketResponse assignTicket(Long ticketId) {
		Ticket ticket=ticketRepo.findById(ticketId)
				.orElseThrow(() -> new NotFoundException("ticket not found of id"+ticketId));
		
	    if (ticket.getAssignedTo() != null) {
	        throw new BadRequestException("Ticket already assigned");
	    }
		
		List<User> agents=userRepo.findByRole(Role.AGENT);
		if(agents.isEmpty()) {
			throw new BadRequestException("no agents found");
		}
		
		User leastLoadedAgent = agents.stream()
			    .min(Comparator.comparingInt(a -> a.getAssignedTickets().size()))
			    .orElseThrow(() -> new BadRequestException("Failed to assign a agent"));

		ticket.setAssignedTo(leastLoadedAgent);
		ticket.setStatus(TicketStatus.IN_PROGRESS);
		Ticket savedTicket=ticketRepo.save(ticket);
		return TicketMapper.toResponse(savedTicket);
	}
	
	public ticketResponse setStatus(Long ticketId,UpdatedStatusRequest request,String email) {
		Ticket ticket=ticketRepo.findById(ticketId)
				.orElseThrow(() -> new NotFoundException("ticket not exists with id"+ ticketId));
		
		User user=userRepo.findByEmail(email)
				.orElseThrow(() -> new NotFoundException("User not exists with email"+ email));
		
		String newStatus=request.getStatus();
		
		if(ticket.getAssignedTo()==null) {
			throw new BadRequestException("No agent assigned for this ticket");
		}
		
		if(!ticket.getAssignedTo().getEmail().equals(user.getEmail())) {
			throw new UnauthorizedException("This ticket is not assigned for you");
		}
		
		TicketStatus newStatusEnum = TicketStatus.valueOf(newStatus.trim().toUpperCase());
	    TicketStatus current = ticket.getStatus();
	    
	    if(current==TicketStatus.OPEN && newStatusEnum!=TicketStatus.IN_PROGRESS) {
	    	throw new BadRequestException("Invalid status transition");
	    }
	    
	    if(current==TicketStatus.IN_PROGRESS && newStatusEnum!=TicketStatus.RESOLVED) {
	    	throw new BadRequestException("Invalid status transition");
	    }
	    
	    if(current==TicketStatus.RESOLVED && newStatusEnum!=TicketStatus.CLOSED) {
	    	throw new BadRequestException("Invalid status transition");
	    }

	    if(current==TicketStatus.CLOSED) {
	    	throw new BadRequestException("Ticket is already closed");
	    }
	    
	    if (newStatus == null || newStatus.trim().isEmpty()) {
	        throw new BadRequestException("Status cannot be null or empty");
	    }
	    
	    ticket.setStatus(newStatusEnum);
	    Ticket newTicket=ticketRepo.save(ticket);
	    return TicketMapper.toResponse(newTicket);
	}
	
	public List<ticketResponse> getTickets(String email) {
		User user=userRepo.findByEmail(email)
				.orElseThrow(() -> new NotFoundException("User not exists with email"+ email));
		Role role=user.getRole();
		List<Ticket> tickets;
		
		if(role==Role.ADMIN) {
			tickets=ticketRepo.findAll();
		}else if(role==Role.AGENT) {
			tickets=ticketRepo.findByAssignedTo(user);
		}else if(role==Role.EMPLOYEE) {
			tickets=ticketRepo.findByCreatedBy(user);
		}else {
			throw new UnauthorizedException("Not a correct role");
		}
		
		if(tickets==null) {
			throw new NotFoundException("No tickets found");
		}
		
		return tickets.stream()
				.map(TicketMapper::toResponse)
				.toList();
	}
	
    public ticketResponse getTicketById(Long ticketId, String email) {

        Ticket ticket = ticketRepo.findById(ticketId)
                .orElseThrow(() -> new NotFoundException("Ticket not found"));

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (user.getRole() == Role.ADMIN) {
            return TicketMapper.toResponse(ticket);
        }

        if (user.getRole() == Role.AGENT &&
                ticket.getAssignedTo() != null &&
                ticket.getAssignedTo().getEmail().equals(user.getEmail())) {
            return TicketMapper.toResponse(ticket);
        }

        if (user.getRole() == Role.EMPLOYEE &&
                ticket.getCreatedBy() != null &&
                ticket.getCreatedBy().getEmail().equals(user.getEmail())) {
            return TicketMapper.toResponse(ticket);
        }

        throw new UnauthorizedException("Access denied");
    }
    
    public ticketResponse updateTicket(Long ticketId,CreateTicketRequest request,String email) {
        Ticket ticket = ticketRepo.findById(ticketId)
                .orElseThrow(() -> new NotFoundException("Ticket not found"));

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found"));

        if (user.getRole() == Role.EMPLOYEE) {
            if (!ticket.getCreatedBy().getEmail().equals(email)) {
                throw new UnauthorizedException("You can only update your own ticket");
            }
        }

        if (user.getRole() == Role.AGENT) {
            if (ticket.getAssignedTo() == null || 
                !ticket.getAssignedTo().getId().equals(email)) {
                throw new UnauthorizedException("You can only update assigned tickets");
            }
        }
        
        ticket.setTitle(request.getTitle());
        ticket.setDescription(request.getDescription());
        ticket.setPriority(request.getPriority());
        
        Ticket updatedTicket=ticketRepo.save(ticket);
        return TicketMapper.toResponse(updatedTicket);
    }
    
    public String deleteTicket(Long ticketId) {
   	Ticket ticket=ticketRepo.findById(ticketId)
   			.orElseThrow(() -> new NotFoundException("ticket not found of"+ticketId));
   	ticketRepo.delete(ticket);
   	return "ticket deleted successfully";
   }
}