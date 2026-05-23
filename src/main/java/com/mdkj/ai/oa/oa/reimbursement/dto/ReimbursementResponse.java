package com.mdkj.ai.oa.oa.reimbursement.dto;

import com.mdkj.ai.oa.oa.reimbursement.domain.ReimbursementStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ReimbursementResponse {

    private Long id;
    private BigDecimal amount;
    private String expenseType;
    private String reason;
    private ReimbursementStatus status;
    private LocalDateTime createdAt;

    public ReimbursementResponse() {
    }

    public ReimbursementResponse(Long id, BigDecimal amount, String expenseType, String reason, ReimbursementStatus status, LocalDateTime createdAt) {
        this.id = id;
        this.amount = amount;
        this.expenseType = expenseType;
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

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getExpenseType() {
        return expenseType;
    }

    public void setExpenseType(String expenseType) {
        this.expenseType = expenseType;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public ReimbursementStatus getStatus() {
        return status;
    }

    public void setStatus(ReimbursementStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
