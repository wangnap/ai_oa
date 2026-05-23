package com.mdkj.ai.oa.oa.approval.dto;

import java.util.List;

public class ApprovalFlowDefinitionRequest {
    private String name;
    private List<ApprovalFlowNodeRequest> nodes;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public List<ApprovalFlowNodeRequest> getNodes() { return nodes; }
    public void setNodes(List<ApprovalFlowNodeRequest> nodes) { this.nodes = nodes; }
}
