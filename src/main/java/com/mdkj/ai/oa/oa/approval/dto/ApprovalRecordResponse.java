package com.mdkj.ai.oa.oa.approval.dto;

import java.time.LocalDateTime;

public class ApprovalRecordResponse {

    private Long id;
    private Long businessId;
    private String taskName;
    private Long approverUserId;
    private String action;
    private String comment;
    private LocalDateTime createdAt;

    public ApprovalRecordResponse() {
    }

    public ApprovalRecordResponse(Long id, Long businessId, String taskName, Long approverUserId, String action, String comment, LocalDateTime createdAt) {
        this.id = id;
        this.businessId = businessId;
        this.taskName = taskName;
        this.approverUserId = approverUserId;
        this.action = action;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBusinessId() {
        return businessId;
    }

    public void setBusinessId(Long businessId) {
        this.businessId = businessId;
    }

    public String getTaskName() {
        return taskName;
    }

    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }

    public Long getApproverUserId() {
        return approverUserId;
    }

    public void setApproverUserId(Long approverUserId) {
        this.approverUserId = approverUserId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
