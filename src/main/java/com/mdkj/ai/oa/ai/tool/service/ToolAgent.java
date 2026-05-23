package com.mdkj.ai.oa.ai.tool.service;

import com.mdkj.ai.oa.oa.leave.dto.CreateLeaveRequest;
import com.mdkj.ai.oa.oa.leave.dto.LeaveResponse;
import com.mdkj.ai.oa.oa.leave.service.LeaveService;
import com.mdkj.ai.oa.oa.task.dto.CreateTaskRequest;
import com.mdkj.ai.oa.oa.task.dto.TaskResponse;
import com.mdkj.ai.oa.oa.task.service.TaskService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class ToolAgent {

    private final LeaveService leaveService;
    private final TaskService taskService;

    public ToolAgent(LeaveService leaveService, TaskService taskService) {
        this.leaveService = leaveService;
        this.taskService = taskService;
    }

    public LeaveResponse createLeave(int days, String reason) {
        return leaveService.create(new CreateLeaveRequest(days, reason), null);
    }

    public TaskResponse createTask(String title, String description, String assignee, LocalDate dueDate) {
        return taskService.create(new CreateTaskRequest(title, description, assignee, dueDate), null);
    }
}
