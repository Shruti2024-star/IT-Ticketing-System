package com.backend.mapper;

import com.backend.dto.CommentRequest;
import com.backend.dto.CommentResponse;
import com.backend.dto.CreateTicketRequest;
import com.backend.entity.Comment;


public class CommentMapper {
	
	//request-->entity
	public static Comment toEntity(CommentRequest request) {
		return Comment.builder()
				.message(request.getMessage())
				.build();
	}
	
	//entity-->response
	public static CommentResponse toResponse(Comment comment) {
		return CommentResponse.builder()
				.id(comment.getId())
				.message(comment.getMessage())
				.createdAt(comment.getCreatedAt())
				.user(
						comment.getUser()!=null?
								comment.getUser().getName():null
						)
				.ticketId(
						comment.getTicket()!=null?
								comment.getTicket().getId():null
						)
				.build();
				
	}
	

}
