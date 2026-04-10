package com.backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.backend.dto.CreateTicketRequest;
import com.backend.dto.UpdatedStatusRequest;
import com.backend.dto.ticketResponse;
import com.backend.security.MyUserDetailsService;
import com.backend.security.UserPrincipal;
import com.backend.service.TicketService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/ticket")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @PostMapping
    @PreAuthorize("hasAuthority('TICKET_CREATE')")
    public ResponseEntity<ticketResponse> createTicket(
             @RequestBody CreateTicketRequest request,
            @AuthenticationPrincipal UserPrincipal userDetails) {

        if (userDetails == null) {
            return ResponseEntity.status(401).build();
        }

        return ResponseEntity.status(201).body(
                ticketService.createTicket(request, userDetails.getUsername())
        );
    }
    
    @PostMapping("/assign/{ticketId}")
	@PreAuthorize("hasAuthority('TICKET_ASSIGN')")
    public ResponseEntity<ticketResponse> assignTicket(@PathVariable Long ticketId){
    	return ResponseEntity.status(201).body(
    			ticketService.assignTicket(ticketId)
    			);
    	
    }
    

    
    @PostMapping("/setstatus/{ticketId}")
	@PreAuthorize("hasAuthority('TICKET_STATUS')")
    public ResponseEntity<ticketResponse> setStatus(
             @PathVariable Long ticketId,@RequestBody UpdatedStatusRequest newStatus,
            @AuthenticationPrincipal UserPrincipal userDetails) {

        if (userDetails == null) {
            return ResponseEntity.status(401).build();
        }

        return ResponseEntity.status(201).body(
                ticketService.setStatus(ticketId,newStatus, userDetails.getUsername())
        );
    }
    
    @GetMapping("/get/{ticketId}")
	@PreAuthorize("hasAuthority('TICKET_VIEWBYID')")
    public ResponseEntity<ticketResponse> getTicketById(@PathVariable Long ticketId ,@AuthenticationPrincipal UserPrincipal userDetails){
    	return ResponseEntity.status(201).body(
    	     	ticketService.getTicketById(ticketId,userDetails.getUsername())
    			);
    	
    }
    
    @GetMapping("/get")
	@PreAuthorize("hasAuthority('TICKET_VIEWALL')")
    public ResponseEntity<List<ticketResponse>> getTickets(@AuthenticationPrincipal UserPrincipal userDetails){
    	return ResponseEntity.status(201).body(
    	     	ticketService.getTickets(userDetails.getUsername())
    			);
    }
    
    @PostMapping("/update/{ticketId}")
	@PreAuthorize("hasAuthority('TICKET_UPDATE')")
    public ResponseEntity<ticketResponse> updateTicket(@PathVariable Long ticketId,@RequestBody CreateTicketRequest request,@AuthenticationPrincipal UserPrincipal userDetails){
    	return ResponseEntity.status(201).body(
    	     	ticketService.updateTicket(ticketId,request,userDetails.getUsername())
    			);
    	
    }
    
    @DeleteMapping("/{ticketId}")
	@PreAuthorize("hasAuthority('TICKET_DELETE')")
    public String deleteUser(@PathVariable Long ticketId) {
    	return ticketService.deleteTicket(ticketId);
    	
    }
    

    

}