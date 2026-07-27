package com.interviewhub.dto.response;


import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class ChatResponse {
    private String id;
    
    private String sessionId;
    
    private String role;
    
    private String content;
    
    private String model;
    
    private LocalDateTime createdAt;
}

