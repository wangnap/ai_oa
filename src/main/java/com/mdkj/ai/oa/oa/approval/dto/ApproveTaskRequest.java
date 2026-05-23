package com.mdkj.ai.oa.oa.approval.dto;

public class ApproveTaskRequest {

    private boolean approved;
    private String comment;

    public boolean isApproved() {
        return approved;
    }

    public void setApproved(boolean approved) {
        this.approved = approved;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
