package com.backend.entity;

import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.*;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Entity
@Table(name="tickets")

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
    
    private String title;
    
    @Enumerated(EnumType.STRING)
    private TicketStatus status;
    
    private String description;
    
    private String priority;
    
    private LocalDateTime createdAt;
    
    @ManyToOne
    @JoinColumn(name="created_by")
    private User createdBy;
    
    @ManyToOne
    @JoinColumn(name="assigned_to")
    private User assignedTo;
    
    @OneToMany(mappedBy="ticket",cascade = CascadeType.ALL)
    private List<Comment> comments=new ArrayList<>();
	

}
