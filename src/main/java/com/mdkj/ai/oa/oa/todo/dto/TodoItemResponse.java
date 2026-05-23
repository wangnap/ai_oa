package com.mdkj.ai.oa.oa.todo.dto;

import java.time.LocalDateTime;

public class TodoItemResponse {

    private String type;
    private String title;
    private String description;
    private LocalDateTime dueTime;
    private String priority;

    public TodoItemResponse() {
    }

    public TodoItemResponse(String type, String title, String description, LocalDateTime dueTime, String priority) {
        this.type = type;
        this.title = title;
        this.description = description;
        this.dueTime = dueTime;
        this.priority = priority;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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

    public LocalDateTime getDueTime() {
        return dueTime;
    }

    public void setDueTime(LocalDateTime dueTime) {
        this.dueTime = dueTime;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }
}
