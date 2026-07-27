package com.interviewhub.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "documents", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "file_hash"}))
@Data
@NoArgsConstructor
public class Document {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = true)
    private User user;

    @Column(nullable = false)
    private String filename;

    @Column(name = "file_type")
    private String fileType;

    @Column(name = "file_hash")
    private String fileHash;

    @Column(name = "file_path")
    private String filePath;

    @Column(columnDefinition = "varchar(50) default 'pending'")
    private String status;

    @Column(name = "chunk_count")
    private Integer chunkCount = 0;

    @ElementCollection
    @CollectionTable(name = "document_topic_tags", joinColumns = @JoinColumn(name = "document_id"))
    @Column(name = "topic_tag")
    private List<String> topicTags = new ArrayList<>();

    @Column(name = "ingested_at")
    private LocalDateTime ingestedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "document", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DocumentChunk> chunks = new ArrayList<>();

    @OneToMany(mappedBy = "document", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Question> questions = new ArrayList<>();
}

