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

import com.backend.dto.CommentRequest;
import com.backend.dto.CommentResponse;
import com.backend.dto.CreateTicketRequest;
import com.backend.dto.ticketResponse;
import com.backend.security.UserPrincipal;
import com.backend.service.CommentService;
import com.backend.service.TicketService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/comment")
@RequiredArgsConstructor
public class CommentController {
	private final CommentService commentService;
	
    @PostMapping("/add/{ticketId}")
	@PreAuthorize("hasAuthority('COMMENT_CREATE')")
    public ResponseEntity<CommentResponse> createComment(
    		@PathVariable Long ticketId,
             @RequestBody CommentRequest request,
            @AuthenticationPrincipal UserPrincipal userDetails) {

        if (userDetails == null) {
            return ResponseEntity.status(401).build();
        }

        return ResponseEntity.status(201).body(
                commentService.createComment(ticketId,request, userDetails.getUsername())
        );
    }

    @GetMapping("/get/{ticketId}")
	@PreAuthorize("hasAuthority('COMMENT_GETALL')")
    public ResponseEntity<List<CommentResponse>> getAllComments(@PathVariable Long ticketId) {

        return ResponseEntity.status(200).body(
                commentService.getAllComments(ticketId)
        );
    }
    
    @DeleteMapping("/delete/{commentId}")
	@PreAuthorize("hasAuthority('COMMENT_DELETE')")
    public ResponseEntity<String> deleteComment(
    		@PathVariable Long commentId,
            @AuthenticationPrincipal UserPrincipal userDetails) {

        if (userDetails == null) {
            return ResponseEntity.status(401).build();
        }

        return ResponseEntity.status(204).body(
                commentService.deleteComment(commentId,userDetails.getUsername())
        );
    }
}
