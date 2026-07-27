package com.interviewhub.util;

import com.interviewhub.dto.response.PageResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DisplayName("PageResponseMapper Tests")
class PageResponseMapperTest {

    @Test
    @DisplayName("toPageResponse - should correctly map Page to PageResponse")
    void toPageResponse_MapsAllFields() {
        List<String> items = List.of("a", "b", "c");
        Page<String> page = new PageImpl<>(items, PageRequest.of(0, 10), 25);

        PageResponse<String> response = PageResponseMapper.toPageResponse(page);

        assertThat(response.getContent()).containsExactlyElementsOf(items);
        assertThat(response.getPageNumber()).isEqualTo(0);
        assertThat(response.getPageSize()).isEqualTo(10);
        assertThat(response.getTotalElements()).isEqualTo(25);
        assertThat(response.getTotalPages()).isEqualTo(3);
        assertThat(response.isFirst()).isTrue();
        assertThat(response.isLast()).isFalse();
    }

    @Test
    @DisplayName("toPageResponse - should identify last page correctly")
    void toPageResponse_LastPage() {
        Page<String> page = new PageImpl<>(List.of("x"), PageRequest.of(2, 10), 25);

        PageResponse<String> response = PageResponseMapper.toPageResponse(page);

        assertThat(response.isLast()).isTrue();
        assertThat(response.isFirst()).isFalse();
    }

    @Test
    @DisplayName("toPageResponse - should handle empty page")
    void toPageResponse_EmptyPage() {
        Page<String> page = new PageImpl<>(List.of(), PageRequest.of(0, 10), 0);

        PageResponse<String> response = PageResponseMapper.toPageResponse(page);

        assertThat(response.getContent()).isEmpty();
        assertThat(response.getTotalElements()).isEqualTo(0);
        assertThat(response.isFirst()).isTrue();
        assertThat(response.isLast()).isTrue();
    }
}
