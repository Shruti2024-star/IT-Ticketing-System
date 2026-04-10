package com.backend.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.backend.entity.TicketStatus;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ticketResponse {
	private Long id;

    private String title;
    
    private TicketStatus status;
    
    private String description;
    
    private String priority;
    
    private LocalDateTime createdAt;
    
    private String  createdBy;

    private String assignedTo;
	

}

