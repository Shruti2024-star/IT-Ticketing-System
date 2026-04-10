package com.backend.exception;


import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ApiError {

    private int status;
    private String message;
    private LocalDateTime timestamp;
}
