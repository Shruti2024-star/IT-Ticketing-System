package com.backend.dto;

import java.time.LocalDateTime;



import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CreateTicketRequest {
    
    private String title;
    
    private String description;
    
    private String priority;
    
}
