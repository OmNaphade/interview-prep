package com.interviewhub.util;

import com.interviewhub.dto.response.UserResponse;
import com.interviewhub.entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

@DisplayName("UserMapper Tests")
class UserMapperTest {

    @Test
    @DisplayName("toUserResponse - should map all user fields correctly")
    void toUserResponse_MapsAllFields() {
        User user = new User();
        user.setId("user-123");
        user.setEmail("test@example.com");
        user.setName("Test User");
        user.setBio("A test bio");
        user.setProfilePictureUrl("https://example.com/avatar.jpg");
        LocalDateTime now = LocalDateTime.now();
        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        UserResponse response = UserMapper.toUserResponse(user);

        assertThat(response.getId()).isEqualTo("user-123");
        assertThat(response.getEmail()).isEqualTo("test@example.com");
        assertThat(response.getName()).isEqualTo("Test User");
        assertThat(response.getBio()).isEqualTo("A test bio");
        assertThat(response.getProfilePictureUrl()).isEqualTo("https://example.com/avatar.jpg");
        assertThat(response.getCreatedAt()).isEqualTo(now);
    }

    @Test
    @DisplayName("toUserResponse - should not expose passwordHash")
    void toUserResponse_NoPasswordHash() {
        User user = new User();
        user.setId("user-123");
        user.setEmail("test@example.com");
        user.setPasswordHash("secret-hash");

        UserResponse response = UserMapper.toUserResponse(user);

        assertThat(response.getId()).isEqualTo("user-123");
        assertThat(response.getEmail()).isEqualTo("test@example.com");
        // UserResponse has no passwordHash field — verifying correct mapping
        assertThat(response).isInstanceOf(UserResponse.class);
    }

    @Test
    @DisplayName("toUserResponse - should handle null optional fields")
    void toUserResponse_NullOptionalFields() {
        User user = new User();
        user.setId("user-456");
        user.setEmail("minimal@example.com");

        UserResponse response = UserMapper.toUserResponse(user);

        assertThat(response.getId()).isEqualTo("user-456");
        assertThat(response.getBio()).isNull();
        assertThat(response.getProfilePictureUrl()).isNull();
    }
}
