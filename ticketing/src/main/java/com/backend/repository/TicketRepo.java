package com.backend.repository;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.backend.entity.Role;
import com.backend.entity.Ticket;
import com.backend.entity.User;


@Repository
public interface TicketRepo extends JpaRepository<Ticket,Long> {
	List<Ticket> findByCreatedBy(User user);
	
	List<Ticket> findByAssignedTo(User user);

}
