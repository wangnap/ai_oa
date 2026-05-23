package com.mdkj.ai.oa.oa.notice.dto;

import java.time.LocalDateTime;

public class NoticeResponse {

    private Long id;
    private String title;
    private String content;
    private String scope;
    private String status;
    private LocalDateTime createdAt;

    public NoticeResponse() {
    }

    public NoticeResponse(Long id, String title, String content, String scope, String status, LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.scope = scope;
        this.status = status;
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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getScope() {
        return scope;
    }

    public void setScope(String scope) {
        this.scope = scope;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
