package com.mdkj.ai.oa.oa.leave.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mdkj.ai.oa.auth.service.AuthService;
import com.mdkj.ai.oa.oa.leave.domain.LeaveStatus;
import com.mdkj.ai.oa.oa.leave.dto.CreateLeaveRequest;
import com.mdkj.ai.oa.oa.leave.dto.LeaveResponse;
import com.mdkj.ai.oa.oa.leave.entity.LeaveRequestEntity;
import com.mdkj.ai.oa.oa.leave.mapper.LeaveRequestMapper;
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
public class LeaveService {

    private final LeaveRequestMapper leaveRequestMapper;
    private final AuthService authService;
    private final RuntimeService runtimeService;

    public LeaveService(
            LeaveRequestMapper leaveRequestMapper,
            AuthService authService,
            RuntimeService runtimeService
    ) {
        this.leaveRequestMapper = leaveRequestMapper;
        this.authService = authService;
        this.runtimeService = runtimeService;
    }

    public LeaveResponse create(CreateLeaveRequest request) {
        return create(request, null);
    }

    @Transactional
    public LeaveResponse create(CreateLeaveRequest request, String authorization) {
        UserEntity user = authService.currentUserEntity(authorization);
        LeaveRequestEntity entity = new LeaveRequestEntity();
        entity.setTenantId(user.getTenantId());
        entity.setApplicantUserId(user.getId());
        entity.setDays(request.getDays());
        entity.setReason(request.getReason());
        entity.setStatus(LeaveStatus.IN_APPROVAL.name());
        leaveRequestMapper.insert(entity);

        Map<String, Object> variables = new HashMap<>();
        variables.put("businessType", "LEAVE");
        variables.put("businessId", entity.getId());
        variables.put("leaveId", entity.getId());
        variables.put("applicantUserId", user.getId());
        ProcessInstance processInstance = runtimeService.startProcessInstanceByKey(
                "leaveApproval",
                "leave:" + entity.getId(),
                variables
        );
        entity.setProcessInstanceId(processInstance.getProcessInstanceId());
        leaveRequestMapper.updateById(entity);
        return toResponse(leaveRequestMapper.selectById(entity.getId()));
    }

    public List<LeaveResponse> list() {
        return leaveRequestMapper.selectList(new LambdaQueryWrapper<LeaveRequestEntity>()
                        .orderByDesc(LeaveRequestEntity::getCreatedAt))
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public LeaveRequestEntity requireEntity(Long id) {
        LeaveRequestEntity entity = leaveRequestMapper.selectById(id);
        if (entity == null) {
            throw new com.mdkj.ai.oa.common.exception.BizException(404, "leave request not found");
        }
        return entity;
    }

    public void updateStatus(Long id, LeaveStatus status) {
        LeaveRequestEntity entity = requireEntity(id);
        entity.setStatus(status.name());
        leaveRequestMapper.updateById(entity);
    }

    public LeaveResponse toResponse(LeaveRequestEntity entity) {
        return new LeaveResponse(
                entity.getId(),
                entity.getDays(),
                entity.getReason(),
                LeaveStatus.valueOf(entity.getStatus()),
                entity.getCreatedAt()
        );
    }
}
