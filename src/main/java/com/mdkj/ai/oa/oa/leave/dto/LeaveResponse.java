package com.mdkj.ai.oa.oa.leave.dto;

import com.mdkj.ai.oa.oa.leave.domain.LeaveStatus;

import java.time.LocalDateTime;

public class LeaveResponse {

    private Long id;
    private Integer days;
    private String reason;
    private LeaveStatus status;
    private LocalDateTime createdAt;

    public LeaveResponse() {
    }

    public LeaveResponse(Long id, Integer days, String reason, LeaveStatus status, LocalDateTime createdAt) {
        this.id = id;
        this.days = days;
        this.reason = reason;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getDays() {
        return days;
    }

    public void setDays(Integer days) {
        this.days = days;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LeaveStatus getStatus() {
        return status;
    }

    public void setStatus(LeaveStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
