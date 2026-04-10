package com.backend.service;


import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import com.backend.dto.CommentRequest;
import com.backend.dto.CommentResponse;
import com.backend.entity.Comment;
import com.backend.entity.Role;
import com.backend.entity.Ticket;
import com.backend.entity.User;
import com.backend.exception.NotFoundException;
import com.backend.exception.UnauthorizedException;
import com.backend.mapper.CommentMapper;
import com.backend.repository.AuthRepo;
import com.backend.repository.CommentRepo;
import com.backend.repository.TicketRepo;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CommentService {
	private final CommentRepo commentRepo;
	private final AuthRepo userRepo;
	private final TicketRepo ticketRepo;
	
	
	public CommentResponse createComment(Long ticketId,CommentRequest request,String email) {
		Ticket ticket=ticketRepo.findById(ticketId)
				.orElseThrow(() -> new NotFoundException("ticket not exists with id"+ ticketId));
		
		User user=userRepo.findByEmail(email)
				.orElseThrow(() -> new NotFoundException("User not exists with email"+ email));
		
		Comment comment =CommentMapper.toEntity(request);
		
		
		comment.setCreatedAt(LocalDateTime.now());
		comment.setUser(user);
		comment.setTicket(ticket);
		
		Comment savedComment=commentRepo.save(comment);
		return CommentMapper.toResponse(savedComment);
	}
	

	public List<CommentResponse> getAllComments(Long ticketId){
		Ticket ticket=ticketRepo.findById(ticketId)
				.orElseThrow(() -> new NotFoundException("ticket not exists with id"+ ticketId));
		
		List<Comment> comments=commentRepo.findByTicketOrderByCreatedAtDesc(ticket);
		
		return comments.stream()
				.map(CommentMapper::toResponse)
				.toList();
		
		
	}
	
	@PreAuthorize("hasAuthority('COMMENT_DELETE')")
	public String deleteComment(Long commentId,String email) {
		Comment comment=commentRepo.findById(commentId)
				.orElseThrow(() -> new NotFoundException("comment not exists with id"+ commentId));
		
		User user=userRepo.findByEmail(email)
				.orElseThrow(() -> new NotFoundException("User not exists with email"+ email));
		
	    boolean isAdmin = user.getRole() == Role.ADMIN;
	    boolean isOwner = comment.getUser().getId().equals(user.getId());

	    if (!isAdmin && !isOwner) {
	        throw new UnauthorizedException("You are not authorized to delete this comment");
	    }
		
		commentRepo.delete(comment);
		return "comment deleted";
	}
}
