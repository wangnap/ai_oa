package com.mdkj.ai.oa.ai.rag.dto;

import java.time.LocalDateTime;

public class KnowledgeDocumentResponse {

    private Long id;
    private String title;
    private int chunkCount;
    private LocalDateTime createdAt;

    public KnowledgeDocumentResponse() {
    }

    public KnowledgeDocumentResponse(Long id, String title, int chunkCount, LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.chunkCount = chunkCount;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getChunkCount() {
        return chunkCount;
    }

    public void setChunkCount(int chunkCount) {
        this.chunkCount = chunkCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
