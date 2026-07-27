package com.interviewhub.controller;

import com.interviewhub.dto.response.PageResponse;
import com.interviewhub.entity.Document;
import com.interviewhub.entity.DocumentChunk;
import com.interviewhub.service.DocumentService;
import com.interviewhub.util.SecurityUtil;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/v1/documents")
public class DocumentController {
    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping("/upload")
    public ResponseEntity<Document> uploadDocument(@RequestParam("file") MultipartFile file) throws IOException {
        String userId = SecurityUtil.getCurrentUserId();
        Document document = documentService.uploadDocument(userId, file);
        return ResponseEntity.status(HttpStatus.CREATED).body(document);
    }

    @GetMapping
    public ResponseEntity<PageResponse<Document>> getUserDocuments(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        String userId = SecurityUtil.getCurrentUserId();
        PageResponse<Document> documents = documentService.getUserDocuments(userId, pageable);
        return ResponseEntity.ok(documents);
    }

    @GetMapping("/{documentId}")
    public ResponseEntity<Document> getDocument(@PathVariable String documentId) {
        String userId = SecurityUtil.getCurrentUserId();
        Document document = documentService.getDocument(userId, documentId);
        return ResponseEntity.ok(document);
    }

    @DeleteMapping("/{documentId}")
    public ResponseEntity<Void> deleteDocument(@PathVariable String documentId) {
        String userId = SecurityUtil.getCurrentUserId();
        documentService.deleteDocument(userId, documentId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{documentId}/chunks")
    public ResponseEntity<PageResponse<DocumentChunk>> getDocumentChunks(
            @PathVariable String documentId,
            @PageableDefault(size = 50, sort = "chunkIndex", direction = Sort.Direction.ASC) Pageable pageable) {
        String userId = SecurityUtil.getCurrentUserId();
        PageResponse<DocumentChunk> chunks = documentService.getDocumentChunks(userId, documentId, pageable);
        return ResponseEntity.ok(chunks);
    }
}
