package com.mdkj.ai.oa.oa.task.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mdkj.ai.oa.auth.service.AuthService;
import com.mdkj.ai.oa.oa.task.domain.TaskStatus;
import com.mdkj.ai.oa.oa.task.dto.CreateTaskRequest;
import com.mdkj.ai.oa.oa.task.dto.TaskResponse;
import com.mdkj.ai.oa.oa.task.entity.TaskEntity;
import com.mdkj.ai.oa.oa.task.mapper.TaskMapper;
import com.mdkj.ai.oa.user.entity.UserEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskService {

    private final TaskMapper taskMapper;
    private final AuthService authService;

    public TaskService(TaskMapper taskMapper, AuthService authService) {
        this.taskMapper = taskMapper;
        this.authService = authService;
    }

    public TaskResponse create(CreateTaskRequest request) {
        return create(request, null);
    }

    public TaskResponse create(CreateTaskRequest request, String authorization) {
        UserEntity user = authService.currentUserEntity(authorization);
        TaskEntity entity = new TaskEntity();
        entity.setTenantId(user.getTenantId());
        entity.setCreatorUserId(user.getId());
        entity.setTitle(request.getTitle());
        entity.setDescription(request.getDescription());
        entity.setAssignee(request.getAssignee());
        entity.setDueDate(request.getDueDate());
        entity.setStatus(TaskStatus.TODO.name());
        taskMapper.insert(entity);
        return toResponse(taskMapper.selectById(entity.getId()));
    }

    public List<TaskResponse> list() {
        return taskMapper.selectList(new LambdaQueryWrapper<TaskEntity>()
                        .orderByDesc(TaskEntity::getCreatedAt))
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private TaskResponse toResponse(TaskEntity entity) {
        return new TaskResponse(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getAssignee(),
                entity.getDueDate(),
                TaskStatus.valueOf(entity.getStatus()),
                entity.getCreatedAt()
        );
    }
}
