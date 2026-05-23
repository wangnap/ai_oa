package com.mdkj.ai.oa.oa.approval.dto;

import com.mdkj.ai.oa.oa.leave.dto.LeaveResponse;
import com.mdkj.ai.oa.oa.reimbursement.dto.ReimbursementResponse;

public class ApprovalTaskResponse {

    private String taskId;
    private String taskName;
    private String processInstanceId;
    private String businessType;
    private LeaveResponse leave;
    private ReimbursementResponse reimbursement;

    public ApprovalTaskResponse() {
    }

    public ApprovalTaskResponse(String taskId, String taskName, String processInstanceId, String businessType, LeaveResponse leave, ReimbursementResponse reimbursement) {
        this.taskId = taskId;
        this.taskName = taskName;
        this.processInstanceId = processInstanceId;
        this.businessType = businessType;
        this.leave = leave;
        this.reimbursement = reimbursement;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getTaskName() {
        return taskName;
    }

    public void setTaskName(String taskName) {
        this.taskName = taskName;
    }

    public String getProcessInstanceId() {
        return processInstanceId;
    }

    public void setProcessInstanceId(String processInstanceId) {
        this.processInstanceId = processInstanceId;
    }

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    public LeaveResponse getLeave() {
        return leave;
    }

    public void setLeave(LeaveResponse leave) {
        this.leave = leave;
    }

    public ReimbursementResponse getReimbursement() {
        return reimbursement;
    }

    public void setReimbursement(ReimbursementResponse reimbursement) {
        this.reimbursement = reimbursement;
    }
}
