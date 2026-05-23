package com.mdkj.ai.oa.oa.approval.controller;

import com.mdkj.ai.oa.common.api.ApiResponse;
import com.mdkj.ai.oa.oa.approval.dto.ApprovalFlowDefinitionRequest;
import com.mdkj.ai.oa.oa.approval.dto.ApprovalFlowDefinitionResponse;
import com.mdkj.ai.oa.oa.approval.dto.ApprovalRecordResponse;
import com.mdkj.ai.oa.oa.approval.dto.ApprovalTaskResponse;
import com.mdkj.ai.oa.oa.approval.dto.ApproveTaskRequest;
import com.mdkj.ai.oa.oa.approval.service.ApprovalFlowDefinitionService;
import com.mdkj.ai.oa.oa.approval.service.ApprovalService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/oa/approvals")
public class ApprovalController {

    private final ApprovalService approvalService;
    private final ApprovalFlowDefinitionService flowDefinitionService;

    public ApprovalController(ApprovalService approvalService, ApprovalFlowDefinitionService flowDefinitionService) {
        this.approvalService = approvalService;
        this.flowDefinitionService = flowDefinitionService;
    }

    @GetMapping("/flows/leave")
    public ApiResponse<ApprovalFlowDefinitionResponse> leaveFlow() {
        return ApiResponse.ok(flowDefinitionService.currentLeaveFlow());
    }

    @PutMapping("/flows/leave")
    public ApiResponse<ApprovalFlowDefinitionResponse> saveLeaveFlow(@RequestBody ApprovalFlowDefinitionRequest request) {
        return ApiResponse.ok(flowDefinitionService.saveLeaveFlow(request));
    }

    @GetMapping("/todo")
    public ApiResponse<List<ApprovalTaskResponse>> todo(@RequestHeader(value = "Authorization", required = false) String authorization) {
        return ApiResponse.ok(approvalService.todo(authorization));
    }

    @PostMapping("/tasks/{taskId}")
    public ApiResponse<Void> approve(
            @PathVariable String taskId,
            @RequestBody ApproveTaskRequest request,
            @RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        approvalService.approve(taskId, request, authorization);
        return ApiResponse.ok();
    }

    @GetMapping("/leaves/{leaveId}/records")
    public ApiResponse<List<ApprovalRecordResponse>> records(@PathVariable Long leaveId) {
        return ApiResponse.ok(approvalService.records(leaveId));
    }

    @GetMapping("/{businessType}/{businessId}/records")
    public ApiResponse<List<ApprovalRecordResponse>> businessRecords(@PathVariable String businessType, @PathVariable Long businessId) {
        return ApiResponse.ok(approvalService.records(businessType.toUpperCase(), businessId));
    }
}
