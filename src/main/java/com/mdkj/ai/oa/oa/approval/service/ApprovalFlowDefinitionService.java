package com.mdkj.ai.oa.oa.approval.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mdkj.ai.oa.common.exception.BizException;
import com.mdkj.ai.oa.oa.approval.dto.ApprovalFlowDefinitionRequest;
import com.mdkj.ai.oa.oa.approval.dto.ApprovalFlowDefinitionResponse;
import com.mdkj.ai.oa.oa.approval.dto.ApprovalFlowNodeRequest;
import com.mdkj.ai.oa.oa.approval.dto.ApprovalFlowNodeResponse;
import com.mdkj.ai.oa.oa.approval.entity.ApprovalFlowDefinitionEntity;
import com.mdkj.ai.oa.oa.approval.mapper.ApprovalFlowDefinitionMapper;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.repository.Deployment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ApprovalFlowDefinitionService {

    private static final Long DEFAULT_TENANT_ID = 1L;
    private static final String LEAVE_BUSINESS_TYPE = "LEAVE";
    private static final String LEAVE_PROCESS_KEY = "leaveApproval";

    private final ApprovalFlowDefinitionMapper flowDefinitionMapper;
    private final RepositoryService repositoryService;
    private final ObjectMapper objectMapper;

    public ApprovalFlowDefinitionService(
            ApprovalFlowDefinitionMapper flowDefinitionMapper,
            RepositoryService repositoryService,
            ObjectMapper objectMapper
    ) {
        this.flowDefinitionMapper = flowDefinitionMapper;
        this.repositoryService = repositoryService;
        this.objectMapper = objectMapper;
    }

    public ApprovalFlowDefinitionResponse currentLeaveFlow() {
        ApprovalFlowDefinitionEntity entity = activeLeaveFlowEntity();
        if (entity == null) {
            return defaultLeaveFlow();
        }
        return toResponse(entity);
    }

    public ApprovalFlowDefinitionEntity activeLeaveFlowEntity() {
        return flowDefinitionMapper.selectOne(new LambdaQueryWrapper<ApprovalFlowDefinitionEntity>()
                .eq(ApprovalFlowDefinitionEntity::getTenantId, DEFAULT_TENANT_ID)
                .eq(ApprovalFlowDefinitionEntity::getBusinessType, LEAVE_BUSINESS_TYPE)
                .eq(ApprovalFlowDefinitionEntity::getActive, 1)
                .orderByDesc(ApprovalFlowDefinitionEntity::getVersionNo)
                .last("LIMIT 1"));
    }

    @Transactional
    public ApprovalFlowDefinitionResponse saveLeaveFlow(ApprovalFlowDefinitionRequest request) {
        List<ApprovalFlowNodeResponse> nodes = normalizeNodes(request.getNodes());
        String name = StringUtils.hasText(request.getName()) ? request.getName().trim() : "请假审批流";

        Integer latestVersion = latestVersion();
        Integer nextVersion = latestVersion == null ? 1 : latestVersion + 1;
        String json = writeNodesJson(nodes);
        String bpmnXml = buildBpmnXml(name, nodes);

        Deployment deployment = repositoryService.createDeployment()
                .name(name + " v" + nextVersion)
                .addString(LEAVE_PROCESS_KEY + "-v" + nextVersion + ".bpmn20.xml", bpmnXml)
                .deploy();

        flowDefinitionMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<ApprovalFlowDefinitionEntity>()
                .eq(ApprovalFlowDefinitionEntity::getTenantId, DEFAULT_TENANT_ID)
                .eq(ApprovalFlowDefinitionEntity::getBusinessType, LEAVE_BUSINESS_TYPE)
                .set(ApprovalFlowDefinitionEntity::getActive, 0));

        ApprovalFlowDefinitionEntity entity = new ApprovalFlowDefinitionEntity();
        entity.setTenantId(DEFAULT_TENANT_ID);
        entity.setBusinessType(LEAVE_BUSINESS_TYPE);
        entity.setProcessKey(LEAVE_PROCESS_KEY);
        entity.setName(name);
        entity.setVersionNo(nextVersion);
        entity.setDefinitionJson(json);
        entity.setDeploymentId(deployment.getId());
        entity.setActive(1);
        flowDefinitionMapper.insert(entity);
        return toResponse(entity);
    }

    public String nextStatusAfterApprove(String currentTaskDefinitionKey) {
        List<ApprovalFlowNodeResponse> nodes = currentLeaveFlow().getNodes();
        for (int i = 0; i < nodes.size(); i++) {
            if (nodes.get(i).getNodeId().equals(currentTaskDefinitionKey)) {
                return i == nodes.size() - 1 ? "APPROVED" : "IN_APPROVAL";
            }
        }
        return "IN_APPROVAL";
    }

    public List<ApprovalFlowNodeResponse> currentNodes() {
        ApprovalFlowDefinitionResponse flow = currentLeaveFlow();
        return flow.getNodes() == null ? Collections.emptyList() : flow.getNodes();
    }

    private ApprovalFlowDefinitionResponse defaultLeaveFlow() {
        List<ApprovalFlowNodeResponse> nodes = new ArrayList<>();
        nodes.add(new ApprovalFlowNodeResponse("managerApproval", "部门负责人审批", "ROLE", "DEPARTMENT_MANAGER"));
        nodes.add(new ApprovalFlowNodeResponse("hrApproval", "HR 审批", "ROLE", "DEPARTMENT_MANAGER"));
        return new ApprovalFlowDefinitionResponse(null, LEAVE_BUSINESS_TYPE, LEAVE_PROCESS_KEY, "请假审批流", 0, null, nodes, null);
    }

    private Integer latestVersion() {
        ApprovalFlowDefinitionEntity latest = flowDefinitionMapper.selectOne(new LambdaQueryWrapper<ApprovalFlowDefinitionEntity>()
                .eq(ApprovalFlowDefinitionEntity::getTenantId, DEFAULT_TENANT_ID)
                .eq(ApprovalFlowDefinitionEntity::getBusinessType, LEAVE_BUSINESS_TYPE)
                .orderByDesc(ApprovalFlowDefinitionEntity::getVersionNo)
                .last("LIMIT 1"));
        return latest == null ? null : latest.getVersionNo();
    }

    private ApprovalFlowDefinitionResponse toResponse(ApprovalFlowDefinitionEntity entity) {
        return new ApprovalFlowDefinitionResponse(
                entity.getId(),
                entity.getBusinessType(),
                entity.getProcessKey(),
                entity.getName(),
                entity.getVersionNo(),
                entity.getDeploymentId(),
                readNodesJson(entity.getDefinitionJson()),
                entity.getUpdatedAt()
        );
    }

    private List<ApprovalFlowNodeResponse> normalizeNodes(List<ApprovalFlowNodeRequest> requestedNodes) {
        if (requestedNodes == null || requestedNodes.isEmpty()) {
            throw new BizException("approval flow must contain at least one approval node");
        }
        List<ApprovalFlowNodeResponse> nodes = new ArrayList<>();
        for (int i = 0; i < requestedNodes.size(); i++) {
            ApprovalFlowNodeRequest request = requestedNodes.get(i);
            String nodeId = StringUtils.hasText(request.getNodeId()) ? safeId(request.getNodeId()) : "approvalNode" + (i + 1);
            String name = StringUtils.hasText(request.getName()) ? request.getName().trim() : "审批节点" + (i + 1);
            String assigneeType = "ROLE";
            String assigneeValue = request.getAssigneeValue() == null ? "" : request.getAssigneeValue().trim();
            if (!StringUtils.hasText(assigneeValue)) {
                throw new BizException(name + " 必须选择审批角色");
            }
            nodes.add(new ApprovalFlowNodeResponse(nodeId, name, assigneeType, assigneeValue));
        }
        return deduplicateNodeIds(nodes);
    }

    private List<ApprovalFlowNodeResponse> deduplicateNodeIds(List<ApprovalFlowNodeResponse> nodes) {
        Map<String, Integer> used = new LinkedHashMap<>();
        for (ApprovalFlowNodeResponse node : nodes) {
            int count = used.getOrDefault(node.getNodeId(), 0);
            used.put(node.getNodeId(), count + 1);
            if (count > 0) {
                node.setNodeId(node.getNodeId() + (count + 1));
            }
        }
        return nodes;
    }

    private String safeId(String value) {
        String cleaned = value.replaceAll("[^A-Za-z0-9_]", "");
        if (!StringUtils.hasText(cleaned)) {
            return "approvalNode";
        }
        if (!Character.isLetter(cleaned.charAt(0))) {
            return "node" + cleaned;
        }
        return cleaned;
    }

    private String writeNodesJson(List<ApprovalFlowNodeResponse> nodes) {
        try {
            return objectMapper.writeValueAsString(nodes);
        } catch (JsonProcessingException exception) {
            throw new BizException(500, "serialize approval flow failed");
        }
    }

    private List<ApprovalFlowNodeResponse> readNodesJson(String json) {
        try {
            return objectMapper.readerForListOf(ApprovalFlowNodeResponse.class).readValue(json);
        } catch (Exception exception) {
            throw new BizException(500, "parse approval flow failed");
        }
    }

    private String buildBpmnXml(String name, List<ApprovalFlowNodeResponse> nodes) {
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<definitions xmlns=\"http://www.omg.org/spec/BPMN/20100524/MODEL\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:flowable=\"http://flowable.org/bpmn\" targetNamespace=\"http://mdkj.com/ai-oa/flowable\">\n");
        xml.append("  <process id=\"").append(LEAVE_PROCESS_KEY).append("\" name=\"").append(escapeXml(name)).append("\" isExecutable=\"true\">\n");
        xml.append("    <startEvent id=\"start\" name=\"Start\"/>\n");
        xml.append("    <sequenceFlow id=\"flow_start_").append(nodes.get(0).getNodeId()).append("\" sourceRef=\"start\" targetRef=\"").append(nodes.get(0).getNodeId()).append("\"/>\n");
        for (int i = 0; i < nodes.size(); i++) {
            ApprovalFlowNodeResponse node = nodes.get(i);
            String gatewayId = node.getNodeId() + "Decision";
            xml.append("    <userTask id=\"").append(node.getNodeId()).append("\" name=\"").append(escapeXml(node.getName())).append("\" flowable:candidateGroups=\"").append(escapeXml(node.getAssigneeValue())).append("\"/>\n");
            xml.append("    <sequenceFlow id=\"flow_").append(node.getNodeId()).append("_gateway\" sourceRef=\"").append(node.getNodeId()).append("\" targetRef=\"").append(gatewayId).append("\"/>\n");
            xml.append("    <exclusiveGateway id=\"").append(gatewayId).append("\" name=\"").append(escapeXml(node.getName())).append(" Decision\"/>\n");
            xml.append("    <sequenceFlow id=\"flow_").append(node.getNodeId()).append("_reject\" sourceRef=\"").append(gatewayId).append("\" targetRef=\"rejectedEnd\">\n");
            xml.append("      <conditionExpression xsi:type=\"tFormalExpression\"><![CDATA[${approved == false}]]></conditionExpression>\n");
            xml.append("    </sequenceFlow>\n");
            String approveTarget = i == nodes.size() - 1 ? "approvedEnd" : nodes.get(i + 1).getNodeId();
            xml.append("    <sequenceFlow id=\"flow_").append(node.getNodeId()).append("_approve\" sourceRef=\"").append(gatewayId).append("\" targetRef=\"").append(approveTarget).append("\">\n");
            xml.append("      <conditionExpression xsi:type=\"tFormalExpression\"><![CDATA[${approved == true}]]></conditionExpression>\n");
            xml.append("    </sequenceFlow>\n");
        }
        xml.append("    <endEvent id=\"approvedEnd\" name=\"Approved\"/>\n");
        xml.append("    <endEvent id=\"rejectedEnd\" name=\"Rejected\"/>\n");
        xml.append("  </process>\n");
        xml.append("</definitions>\n");
        return xml.toString();
    }

    private String escapeXml(String value) {
        return value == null ? "" : value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
