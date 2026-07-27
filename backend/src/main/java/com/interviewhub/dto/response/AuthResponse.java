package com.interviewhub.dto.response;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class AuthResponse {
    private String token;
    
    private String type = "Bearer";
    
    private String refreshToken;
    
    private UserResponse user;
}

