package com.interviewhub.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Qualifier;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CompositeAiService Tests")
class CompositeAiServiceTest {

    @Mock @Qualifier("groqService") private AiService groqService;
    @Mock @Qualifier("ollamaService") private AiService ollamaService;

    private CompositeAiService compositeAiService;

    @BeforeEach
    void setUp() {
        compositeAiService = new CompositeAiService(groqService, ollamaService);
    }

    @Test
    @DisplayName("chat - should use Groq when available")
    void chat_UsesGroqFirst() {
        when(groqService.chat("Hello")).thenReturn("Groq reply");

        String result = compositeAiService.chat("Hello");

        assertThat(result).isEqualTo("Groq reply");
        verify(ollamaService, never()).chat(any());
    }

    @Test
    @DisplayName("chat - should fallback to Ollama when Groq fails")
    void chat_FallsBackToOllama() {
        when(groqService.chat("Hello")).thenThrow(new RuntimeException("Groq down"));
        when(ollamaService.isAvailable()).thenReturn(true);
        when(ollamaService.chat("Hello")).thenReturn("Ollama reply");

        String result = compositeAiService.chat("Hello");

        assertThat(result).isEqualTo("Ollama reply");
    }

    @Test
    @DisplayName("chat - should rethrow when both services fail")
    void chat_BothFail() {
        RuntimeException groqError = new RuntimeException("Groq down");
        when(groqService.chat("Hello")).thenThrow(groqError);
        when(ollamaService.isAvailable()).thenReturn(false);

        assertThatThrownBy(() -> compositeAiService.chat("Hello"))
                .isSameAs(groqError);
    }

    @Test
    @DisplayName("isAvailable - should return true when Groq is available")
    void isAvailable_GroqAvailable() {
        when(groqService.isAvailable()).thenReturn(true);
        assertThat(compositeAiService.isAvailable()).isTrue();
    }

    @Test
    @DisplayName("isAvailable - should return false when both unavailable")
    void isAvailable_NoneAvailable() {
        when(groqService.isAvailable()).thenReturn(false);
        when(ollamaService.isAvailable()).thenReturn(false);
        assertThat(compositeAiService.isAvailable()).isFalse();
    }

    @Test
    @DisplayName("reviewCode - should fallback to Ollama when Groq fails")
    void reviewCode_FallsBackToOllama() {
        when(groqService.reviewCode("code", "java")).thenThrow(new RuntimeException("Groq down"));
        when(ollamaService.isAvailable()).thenReturn(true);
        when(ollamaService.reviewCode("code", "java")).thenReturn("Ollama review");

        String result = compositeAiService.reviewCode("code", "java");

        assertThat(result).isEqualTo("Ollama review");
    }
}
