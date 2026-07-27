package com.interviewhub.dto.response;


import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class UserResponse {
    private String id;
    
    private String email;
    
    private String name;
    
    private String bio;
    
    private String profilePictureUrl;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}

