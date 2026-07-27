package com.interviewhub.service;

import com.interviewhub.entity.DocumentChunk;
import com.interviewhub.repository.DocumentChunkRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RagService {
    private static final Logger log = LoggerFactory.getLogger(RagService.class);
    private final DocumentChunkRepository documentChunkRepository;
    private final AiService aiService;
    private final EmbeddingService embeddingService;

    public RagService(DocumentChunkRepository documentChunkRepository,
                      AiService aiService,
                      EmbeddingService embeddingService) {
        this.documentChunkRepository = documentChunkRepository;
        this.aiService = aiService;
        this.embeddingService = embeddingService;
    }

    public String generateAnswerFromDocuments(String query, String documentId) {
        try {
            List<DocumentChunk> relevantChunks = documentChunkRepository.findByDocumentId(documentId,
                    PageRequest.of(0, 5)).getContent();
            if (relevantChunks.isEmpty()) return "No relevant information found in documents.";

            StringBuilder context = new StringBuilder("Based on the provided documents:\n\n");
            for (int i = 0; i < relevantChunks.size(); i++) {
                context.append("Excerpt ").append(i + 1).append(":\n")
                        .append(relevantChunks.get(i).getChunkText()).append("\n\n");
            }

            String prompt = context + "\nAnswer: " + query;
            return aiService.chat(prompt);
        } catch (Exception e) {
            log.error("Error generating RAG answer: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to generate answer from documents");
        }
    }

    public String searchAndAnswer(String query, List<DocumentChunk> chunks) {
        StringBuilder context = new StringBuilder("Information relevant to your query:\n\n");
        for (int i = 0; i < Math.min(5, chunks.size()); i++) {
            context.append("- ").append(chunks.get(i).getChunkText()).append("\n");
        }
        String prompt = context + "\nAnswer: " + query;
        return aiService.chat(prompt);
    }
}
