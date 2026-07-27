package com.interviewhub.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdminUserResponse {
    private String id;
    private String email;
    private String name;
    private String role;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
