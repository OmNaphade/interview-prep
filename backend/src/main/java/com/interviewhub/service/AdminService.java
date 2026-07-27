package com.interviewhub.service;

import com.interviewhub.dto.response.AdminUserResponse;
import com.interviewhub.dto.response.PageResponse;
import com.interviewhub.entity.User;
import com.interviewhub.repository.UserRepository;
import com.interviewhub.util.PageResponseMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@Transactional
public class AdminService {
    private static final Logger log = LoggerFactory.getLogger(AdminService.class);
    private final UserRepository userRepository;

    public AdminService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public PageResponse<AdminUserResponse> getAllUsers(Pageable pageable) {
        Page<User> users = userRepository.findAll(pageable);
        Page<AdminUserResponse> dtoPage = users.map(this::toAdminUserResponse);
        return PageResponseMapper.toPageResponse(dtoPage);
    }

    public Map<String, Object> getStatistics() {
        return Map.of(
                "totalUsers", userRepository.count(),
                "timestamp", LocalDateTime.now()
        );
    }

    public void deleteUser(String userId) {
        userRepository.deleteById(userId);
        log.info("Admin deleted user: {}", userId);
    }

    private AdminUserResponse toAdminUserResponse(User user) {
        AdminUserResponse dto = new AdminUserResponse();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setName(user.getName());
        dto.setRole(user.getRole());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());
        return dto;
    }
}
