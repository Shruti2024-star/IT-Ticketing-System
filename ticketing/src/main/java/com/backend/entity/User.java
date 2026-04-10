package com.backend.entity;

import java.util.ArrayList;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name="users")

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	private String email;
	
	private String password;
	
	private String name;
	
    @Enumerated(EnumType.STRING)
    private Role role;
    
    @JsonIgnore
    @OneToMany(mappedBy="createdBy")
    List<Ticket> createdTickets=new ArrayList<>();
    
    @JsonIgnore
    @OneToMany(mappedBy="assignedTo")
    List <Ticket> assignedTickets=new ArrayList<>();
    
    @JsonIgnore
    @OneToMany(mappedBy="user")
    List<Comment> comments=new ArrayList<>();
    
    
}
