package com.interviewhub.service;

import com.interviewhub.dto.response.PageResponse;
import com.interviewhub.entity.Document;
import com.interviewhub.entity.DocumentChunk;
import com.interviewhub.entity.User;
import com.interviewhub.exception.BadRequestException;
import com.interviewhub.exception.ResourceNotFoundException;
import com.interviewhub.repository.DocumentChunkRepository;
import com.interviewhub.repository.DocumentRepository;
import com.interviewhub.repository.UserRepository;
import com.interviewhub.util.PageResponseMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;

@Service
@Transactional
public class DocumentService {
    private static final Logger log = LoggerFactory.getLogger(DocumentService.class);
    private final DocumentRepository documentRepository;
    private final DocumentChunkRepository documentChunkRepository;
    private final UserRepository userRepository;
    private final DocumentParserService parserService;
    private final EmbeddingService embeddingService;

    @Autowired
    public DocumentService(DocumentRepository documentRepository,
                           DocumentChunkRepository documentChunkRepository,
                           UserRepository userRepository,
                           DocumentParserService parserService,
                           EmbeddingService embeddingService) {
        this.documentRepository = documentRepository;
        this.documentChunkRepository = documentChunkRepository;
        this.userRepository = userRepository;
        this.parserService = parserService;
        this.embeddingService = embeddingService;
    }

    @Value("${app.external.file-upload-path:./uploads}")
    private String uploadPath;

    public Document uploadDocument(String userId, MultipartFile file) throws IOException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }

        String fileType = file.getContentType();
        if (!isAllowedFileType(fileType)) {
            throw new BadRequestException("File type not allowed. Supported: PDF, DOCX, TXT, MD");
        }

        String fileHash = calculateFileHash(file.getBytes());

        if (documentRepository.findByUserIdAndFileHash(userId, fileHash).isPresent()) {
            throw new BadRequestException("Document already uploaded");
        }

        String filePath = saveFile(file);

        Document document = new Document();
        document.setUser(user);
        document.setFilename(file.getOriginalFilename());
        document.setFileType(fileType);
        document.setFileHash(fileHash);
        document.setFilePath(filePath);
        document.setStatus("processing");

        document = documentRepository.save(document);
        parseDocument(document);

        log.info("Document uploaded: {} by user: {}", document.getId(), userId);
        return document;
    }

    private void parseDocument(Document document) {
        try {
            List<String> chunks;
            String fileType = document.getFileType();

            if ("application/pdf".equals(fileType)) {
                chunks = parserService.parsePdf(document.getFilePath());
            } else if (fileType != null && (fileType.contains("word") || fileType.contains("msword"))) {
                chunks = parserService.parseDocx(document.getFilePath());
            } else if ("text/plain".equals(fileType)) {
                chunks = parserService.parseText(document.getFilePath());
            } else if ("text/markdown".equals(fileType) || (fileType != null && fileType.contains("markdown"))) {
                chunks = parserService.parseMarkdown(document.getFilePath());
            } else {
                throw new BadRequestException("Unsupported file type");
            }

            int index = 0;
            for (String chunkText : chunks) {
                byte[] embedding = embeddingService.generateEmbedding(chunkText);

                DocumentChunk chunk = new DocumentChunk();
                chunk.setDocument(document);
                chunk.setChunkText(chunkText);
                chunk.setSource(document.getFilename());
                chunk.setChunkIndex(index++);
                chunk.setEmbedding(embedding);

                documentChunkRepository.save(chunk);
            }

            document.setChunkCount(chunks.size());
            document.setStatus("completed");
            document.setIngestedAt(LocalDateTime.now());
            documentRepository.save(document);

            log.info("Document processed: {} with {} chunks", document.getId(), chunks.size());
        } catch (Exception e) {
            document.setStatus("failed");
            documentRepository.save(document);
            log.error("Error processing document: {}", document.getId(), e);
        }
    }

    public PageResponse<Document> getUserDocuments(String userId, Pageable pageable) {
        Page<Document> documents = documentRepository.findByUserId(userId, pageable);
        return PageResponseMapper.toPageResponse(documents);
    }

    public Document getDocument(String userId, String documentId) {
        return documentRepository.findById(documentId)
                .filter(doc -> doc.getUser().getId().equals(userId))
                .orElseThrow(() -> new ResourceNotFoundException("Document not found"));
    }

    public void deleteDocument(String userId, String documentId) {
        Document document = getDocument(userId, documentId);
        documentRepository.delete(document);
        deleteFile(document.getFilePath());
        log.info("Document deleted: {}", documentId);
    }

    public PageResponse<DocumentChunk> getDocumentChunks(String userId, String documentId, Pageable pageable) {
        getDocument(userId, documentId);
        Page<DocumentChunk> chunks = documentChunkRepository.findByDocumentId(documentId, pageable);
        return PageResponseMapper.toPageResponse(chunks);
    }

    private String calculateFileHash(byte[] fileBytes) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(fileBytes);
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }

    private boolean isAllowedFileType(String fileType) {
        return fileType != null && (
                "application/pdf".equals(fileType) ||
                fileType.contains("word") ||
                fileType.contains("msword") ||
                "text/plain".equals(fileType) ||
                "text/markdown".equals(fileType) ||
                fileType.contains("markdown")
        );
    }

    private String saveFile(MultipartFile file) throws IOException {
        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Files.createDirectories(Paths.get(uploadPath));
        Path filePath = Paths.get(uploadPath, fileName);
        file.transferTo(filePath.toFile());
        return filePath.toString();
    }

    private void deleteFile(String filePath) {
        try {
            Files.deleteIfExists(Paths.get(filePath));
        } catch (Exception e) {
            log.warn("Failed to delete file: {}", filePath, e);
        }
    }
}
