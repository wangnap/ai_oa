package com.mdkj.ai.oa.oa.approval.dto;

public class ApprovalFlowNodeResponse {
    private String nodeId;
    private String name;
    private String assigneeType;
    private String assigneeValue;

    public ApprovalFlowNodeResponse() {
    }

    public ApprovalFlowNodeResponse(String nodeId, String name, String assigneeType, String assigneeValue) {
        this.nodeId = nodeId;
        this.name = name;
        this.assigneeType = assigneeType;
        this.assigneeValue = assigneeValue;
    }

    public String getNodeId() { return nodeId; }
    public void setNodeId(String nodeId) { this.nodeId = nodeId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAssigneeType() { return assigneeType; }
    public void setAssigneeType(String assigneeType) { this.assigneeType = assigneeType; }
    public String getAssigneeValue() { return assigneeValue; }
    public void setAssigneeValue(String assigneeValue) { this.assigneeValue = assigneeValue; }
}
