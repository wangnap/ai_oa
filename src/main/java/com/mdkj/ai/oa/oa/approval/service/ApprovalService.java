package com.mdkj.ai.oa.oa.approval.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mdkj.ai.oa.auth.service.AuthService;
import com.mdkj.ai.oa.common.exception.BizException;
import com.mdkj.ai.oa.oa.approval.dto.ApprovalRecordResponse;
import com.mdkj.ai.oa.oa.approval.dto.ApprovalTaskResponse;
import com.mdkj.ai.oa.oa.approval.dto.ApproveTaskRequest;
import com.mdkj.ai.oa.oa.approval.entity.ApprovalRecordEntity;
import com.mdkj.ai.oa.oa.approval.mapper.ApprovalRecordMapper;
import com.mdkj.ai.oa.oa.leave.domain.LeaveStatus;
import com.mdkj.ai.oa.oa.leave.entity.LeaveRequestEntity;
import com.mdkj.ai.oa.oa.leave.service.LeaveService;
import com.mdkj.ai.oa.oa.reimbursement.domain.ReimbursementStatus;
import com.mdkj.ai.oa.oa.reimbursement.entity.ReimbursementEntity;
import com.mdkj.ai.oa.oa.reimbursement.service.ReimbursementService;
import com.mdkj.ai.oa.user.dto.RoleResponse;
import com.mdkj.ai.oa.user.entity.UserEntity;
import com.mdkj.ai.oa.user.service.RbacService;
import org.flowable.engine.TaskService;
import org.flowable.task.api.Task;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ApprovalService {

    private final TaskService flowableTaskService;
    private final LeaveService leaveService;
    private final ReimbursementService reimbursementService;
    private final AuthService authService;
    private final ApprovalRecordMapper approvalRecordMapper;
    private final ApprovalFlowDefinitionService flowDefinitionService;
    private final RbacService rbacService;

    public ApprovalService(
            TaskService flowableTaskService,
            LeaveService leaveService,
            ReimbursementService reimbursementService,
            AuthService authService,
            ApprovalRecordMapper approvalRecordMapper,
            ApprovalFlowDefinitionService flowDefinitionService,
            RbacService rbacService
    ) {
        this.flowableTaskService = flowableTaskService;
        this.leaveService = leaveService;
        this.reimbursementService = reimbursementService;
        this.authService = authService;
        this.approvalRecordMapper = approvalRecordMapper;
        this.flowDefinitionService = flowDefinitionService;
        this.rbacService = rbacService;
    }

    public List<ApprovalTaskResponse> todo(String authorization) {
        UserEntity user = authService.currentUserEntity(authorization);
        List<Task> tasks = flowableTaskService.createTaskQuery()
                .or()
                .taskAssignee(user.getUsername())
                .taskCandidateGroupIn(roleCodes(user))
                .endOr()
                .orderByTaskCreateTime()
                .desc()
                .list();
        return tasks.stream()
                .map(this::toTaskResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void approve(String taskId, ApproveTaskRequest request, String authorization) {
        UserEntity user = authService.currentUserEntity(authorization);
        Task task = flowableTaskService.createTaskQuery()
                .taskId(taskId)
                .or()
                .taskAssignee(user.getUsername())
                .taskCandidateGroupIn(roleCodes(user))
                .endOr()
                .singleResult();
        if (task == null) {
            throw new BizException(404, "approval task not found");
        }
        if (task.getAssignee() == null) {
            flowableTaskService.claim(taskId, user.getUsername());
        }

        String businessType = businessType(taskId);
        Long businessId = businessId(taskId, businessType);

        ApprovalRecordEntity record = new ApprovalRecordEntity();
        record.setTenantId(entityTenantId(businessType, businessId));
        record.setBusinessType(businessType);
        record.setBusinessId(businessId);
        record.setTaskId(taskId);
        record.setTaskName(task.getName());
        record.setApproverUserId(user.getId());
        record.setAction(request.isApproved() ? "APPROVED" : "REJECTED");
        record.setComment(request.getComment());
        approvalRecordMapper.insert(record);

        updateBusinessStatus(businessType, businessId, task.getTaskDefinitionKey(), request.isApproved());

        Map<String, Object> variables = new HashMap<>();
        variables.put("approved", request.isApproved());
        flowableTaskService.complete(taskId, variables);
    }

    public List<ApprovalRecordResponse> records(Long leaveId) {
        return records("LEAVE", leaveId);
    }

    public List<ApprovalRecordResponse> records(String businessType, Long businessId) {
        return approvalRecordMapper.selectList(new LambdaQueryWrapper<ApprovalRecordEntity>()
                        .eq(ApprovalRecordEntity::getBusinessType, businessType)
                        .eq(ApprovalRecordEntity::getBusinessId, businessId)
                        .orderByAsc(ApprovalRecordEntity::getCreatedAt))
                .stream()
                .map(record -> new ApprovalRecordResponse(
                        record.getId(),
                        record.getBusinessId(),
                        record.getTaskName(),
                        record.getApproverUserId(),
                        record.getAction(),
                        record.getComment(),
                        record.getCreatedAt()
                ))
                .collect(Collectors.toList());
    }

    private ApprovalTaskResponse toTaskResponse(Task task) {
        String businessType = businessType(task.getId());
        Long businessId = businessId(task.getId(), businessType);
        if ("REIMBURSEMENT".equals(businessType)) {
            ReimbursementEntity reimbursement = reimbursementService.requireEntity(businessId);
            return new ApprovalTaskResponse(task.getId(), task.getName(), task.getProcessInstanceId(), businessType, null, reimbursementService.toResponse(reimbursement));
        }
        LeaveRequestEntity leave = leaveService.requireEntity(businessId);
        return new ApprovalTaskResponse(task.getId(), task.getName(), task.getProcessInstanceId(), businessType, leaveService.toResponse(leave), null);
    }

    private List<String> roleCodes(UserEntity user) {
        List<String> codes = rbacService.rolesOfUser(user.getId()).stream()
                .map(RoleResponse::getCode)
                .collect(Collectors.toList());
        if (codes.isEmpty() && user.getRole() != null) {
            codes.add(user.getRole());
        }
        return codes;
    }

    private String businessType(String taskId) {
        Object value = flowableTaskService.getVariable(taskId, "businessType");
        return value == null ? "LEAVE" : String.valueOf(value);
    }

    private Long businessId(String taskId, String businessType) {
        Object value = flowableTaskService.getVariable(taskId, "businessId");
        if (value == null && "LEAVE".equals(businessType)) {
            value = flowableTaskService.getVariable(taskId, "leaveId");
        }
        if (value == null && "REIMBURSEMENT".equals(businessType)) {
            value = flowableTaskService.getVariable(taskId, "reimbursementId");
        }
        return Long.valueOf(String.valueOf(value));
    }

    private Long entityTenantId(String businessType, Long businessId) {
        if ("REIMBURSEMENT".equals(businessType)) {
            return reimbursementService.requireEntity(businessId).getTenantId();
        }
        return leaveService.requireEntity(businessId).getTenantId();
    }

    private void updateBusinessStatus(String businessType, Long businessId, String taskDefinitionKey, boolean approved) {
        if ("REIMBURSEMENT".equals(businessType)) {
            reimbursementService.updateStatus(businessId, approved ? nextReimbursementStatus(taskDefinitionKey) : ReimbursementStatus.REJECTED);
            return;
        }
        leaveService.updateStatus(businessId, approved ? LeaveStatus.valueOf(flowDefinitionService.nextStatusAfterApprove(taskDefinitionKey)) : LeaveStatus.REJECTED);
    }

    private ReimbursementStatus nextReimbursementStatus(String taskDefinitionKey) {
        return "financeApproval".equals(taskDefinitionKey) ? ReimbursementStatus.APPROVED : ReimbursementStatus.IN_APPROVAL;
    }
}
