package com.mdkj.ai.oa.oa.todo.controller;

import com.mdkj.ai.oa.common.api.ApiResponse;
import com.mdkj.ai.oa.oa.todo.dto.TodoSummaryResponse;
import com.mdkj.ai.oa.oa.todo.service.TodoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/oa/todos")
public class TodoController {

    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @GetMapping("/today")
    public ApiResponse<TodoSummaryResponse> today(@RequestHeader(value = "Authorization", required = false) String authorization) {
        return ApiResponse.ok(todoService.today(authorization));
    }
}
