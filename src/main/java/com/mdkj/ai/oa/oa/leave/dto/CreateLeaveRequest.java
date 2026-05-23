package com.mdkj.ai.oa.oa.leave.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;

public class CreateLeaveRequest {

    @Min(value = 1, message = "请假天数必须大于 0")
    private int days;

    @NotBlank(message = "请假原因不能为空")
    private String reason;

    public CreateLeaveRequest() {
    }

    public CreateLeaveRequest(int days, String reason) {
        this.days = days;
        this.reason = reason;
    }

    public int getDays() {
        return days;
    }

    public void setDays(int days) {
        this.days = days;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
