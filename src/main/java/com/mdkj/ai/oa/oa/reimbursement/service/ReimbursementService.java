package com.mdkj.ai.oa.oa.reimbursement.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mdkj.ai.oa.auth.service.AuthService;
import com.mdkj.ai.oa.common.exception.BizException;
import com.mdkj.ai.oa.oa.reimbursement.domain.ReimbursementStatus;
import com.mdkj.ai.oa.oa.reimbursement.dto.CreateReimbursementRequest;
import com.mdkj.ai.oa.oa.reimbursement.dto.ReimbursementResponse;
import com.mdkj.ai.oa.oa.reimbursement.entity.ReimbursementEntity;
import com.mdkj.ai.oa.oa.reimbursement.mapper.ReimbursementMapper;
import com.mdkj.ai.oa.user.entity.UserEntity;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.runtime.ProcessInstance;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReimbursementService {

    private final ReimbursementMapper reimbursementMapper;
    private final AuthService authService;
    private final RuntimeService runtimeService;

    public ReimbursementService(ReimbursementMapper reimbursementMapper, AuthService authService, RuntimeService runtimeService) {
        this.reimbursementMapper = reimbursementMapper;
        this.authService = authService;
        this.runtimeService = runtimeService;
    }

    @Transactional
    public ReimbursementResponse create(CreateReimbursementRequest request, String authorization) {
        UserEntity user = authService.currentUserEntity(authorization);
        ReimbursementEntity entity = new ReimbursementEntity();
        entity.setTenantId(user.getTenantId());
        entity.setApplicantUserId(user.getId());
        entity.setAmount(request.getAmount());
        entity.setExpenseType(request.getExpenseType());
        entity.setReason(request.getReason());
        entity.setStatus(ReimbursementStatus.IN_APPROVAL.name());
        reimbursementMapper.insert(entity);

        Map<String, Object> variables = new HashMap<>();
        variables.put("businessType", "REIMBURSEMENT");
        variables.put("businessId", entity.getId());
        variables.put("reimbursementId", entity.getId());
        variables.put("applicantUserId", user.getId());
        ProcessInstance processInstance = runtimeService.startProcessInstanceByKey(
                "reimbursementApproval",
                "reimbursement:" + entity.getId(),
                variables
        );
        entity.setProcessInstanceId(processInstance.getProcessInstanceId());
        reimbursementMapper.updateById(entity);
        return toResponse(reimbursementMapper.selectById(entity.getId()));
    }

    public List<ReimbursementResponse> list() {
        return reimbursementMapper.selectList(new LambdaQueryWrapper<ReimbursementEntity>()
                        .orderByDesc(ReimbursementEntity::getCreatedAt))
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public ReimbursementEntity requireEntity(Long id) {
        ReimbursementEntity entity = reimbursementMapper.selectById(id);
        if (entity == null) {
            throw new BizException(404, "reimbursement not found");
        }
        return entity;
    }

    public void updateStatus(Long id, ReimbursementStatus status) {
        ReimbursementEntity entity = requireEntity(id);
        entity.setStatus(status.name());
        reimbursementMapper.updateById(entity);
    }

    public ReimbursementResponse toResponse(ReimbursementEntity entity) {
        return new ReimbursementResponse(
                entity.getId(),
                entity.getAmount(),
                entity.getExpenseType(),
                entity.getReason(),
                ReimbursementStatus.valueOf(entity.getStatus()),
                entity.getCreatedAt()
        );
    }
}
