package com.interviewhub.service;

import com.interviewhub.dto.response.AdminUserResponse;
import com.interviewhub.dto.response.PageResponse;
import com.interviewhub.entity.User;
import com.interviewhub.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AdminService Tests")
class AdminServiceTest {

    @Mock private UserRepository userRepository;

    @InjectMocks private AdminService adminService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId("user-123");
        testUser.setEmail("test@example.com");
        testUser.setName("Test User");
        testUser.setRole("USER");
    }

    @Test
    @DisplayName("getAllUsers - should return paginated user list")
    void getAllUsers_ReturnsPaginatedList() {
        Page<User> page = new PageImpl<>(List.of(testUser), PageRequest.of(0, 20), 1);
        when(userRepository.findAll(any(org.springframework.data.domain.Pageable.class))).thenReturn(page);

        PageResponse<AdminUserResponse> response = adminService.getAllUsers(PageRequest.of(0, 20));

        assertThat(response.getContent()).hasSize(1);
        assertThat(response.getContent().get(0).getEmail()).isEqualTo("test@example.com");
        assertThat(response.getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("getStatistics - should return stats map with totalUsers")
    void getStatistics_ReturnsStats() {
        when(userRepository.count()).thenReturn(42L);

        Map<String, Object> stats = adminService.getStatistics();

        assertThat(stats).containsKey("totalUsers");
        assertThat(stats.get("totalUsers")).isEqualTo(42L);
    }

    @Test
    @DisplayName("deleteUser - should call repository deleteById")
    void deleteUser_CallsRepository() {
        doNothing().when(userRepository).deleteById("user-123");

        assertThatCode(() -> adminService.deleteUser("user-123"))
                .doesNotThrowAnyException();

        verify(userRepository).deleteById("user-123");
    }
}
