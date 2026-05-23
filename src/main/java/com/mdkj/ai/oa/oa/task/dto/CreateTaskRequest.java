package com.mdkj.ai.oa.oa.task.dto;

import javax.validation.constraints.NotBlank;
import java.time.LocalDate;

public class CreateTaskRequest {

    @NotBlank(message = "任务标题不能为空")
    private String title;
    private String description;
    private String assignee;
    private LocalDate dueDate;

    public CreateTaskRequest() {
    }

    public CreateTaskRequest(String title, String description, String assignee, LocalDate dueDate) {
        this.title = title;
        this.description = description;
        this.assignee = assignee;
        this.dueDate = dueDate;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAssignee() {
        return assignee;
    }

    public void setAssignee(String assignee) {
        this.assignee = assignee;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }
}
