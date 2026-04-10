package com.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.backend.entity.Comment;
import com.backend.entity.Ticket;
import com.backend.entity.User;


@Repository
public interface CommentRepo extends JpaRepository<Comment,Long> {
	List<Comment> findByTicketOrderByCreatedAtDesc(Ticket ticket);


}
