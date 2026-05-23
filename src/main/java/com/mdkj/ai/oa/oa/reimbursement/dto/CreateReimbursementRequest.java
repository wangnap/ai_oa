package com.mdkj.ai.oa.oa.reimbursement.dto;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

public class CreateReimbursementRequest {

    @NotNull(message = "报销金额不能为空")
    @DecimalMin(value = "0.01", message = "报销金额必须大于0")
    private BigDecimal amount;

    @NotBlank(message = "费用类型不能为空")
    private String expenseType;

    @NotBlank(message = "报销事由不能为空")
    private String reason;

    public CreateReimbursementRequest() {
    }

    public CreateReimbursementRequest(BigDecimal amount, String expenseType, String reason) {
        this.amount = amount;
        this.expenseType = expenseType;
        this.reason = reason;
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
}
