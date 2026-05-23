package com.mdkj.ai.oa.oa.approval.dto;

import java.time.LocalDateTime;
import java.util.List;

public class ApprovalFlowDefinitionResponse {
    private Long id;
    private String businessType;
    private String processKey;
    private String name;
    private Integer versionNo;
    private String deploymentId;
    private List<ApprovalFlowNodeResponse> nodes;
    private LocalDateTime updatedAt;

    public ApprovalFlowDefinitionResponse() {
    }

    public ApprovalFlowDefinitionResponse(Long id, String businessType, String processKey, String name, Integer versionNo, String deploymentId, List<ApprovalFlowNodeResponse> nodes, LocalDateTime updatedAt) {
        this.id = id;
        this.businessType = businessType;
        this.processKey = processKey;
        this.name = name;
        this.versionNo = versionNo;
        this.deploymentId = deploymentId;
        this.nodes = nodes;
        this.updatedAt = updatedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getBusinessType() { return businessType; }
    public void setBusinessType(String businessType) { this.businessType = businessType; }
    public String getProcessKey() { return processKey; }
    public void setProcessKey(String processKey) { this.processKey = processKey; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getVersionNo() { return versionNo; }
    public void setVersionNo(Integer versionNo) { this.versionNo = versionNo; }
    public String getDeploymentId() { return deploymentId; }
    public void setDeploymentId(String deploymentId) { this.deploymentId = deploymentId; }
    public List<ApprovalFlowNodeResponse> getNodes() { return nodes; }
    public void setNodes(List<ApprovalFlowNodeResponse> nodes) { this.nodes = nodes; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
