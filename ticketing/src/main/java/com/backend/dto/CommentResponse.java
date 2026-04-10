package com.backend.dto;

import java.time.LocalDateTime;

import com.backend.entity.TicketStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CommentResponse {
	private Long id;
	private String message;
	private LocalDateTime createdAt;
	private String user;
	private Long ticketId;
	

}
