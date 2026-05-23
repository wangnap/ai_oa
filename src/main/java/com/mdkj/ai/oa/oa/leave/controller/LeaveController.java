package com.mdkj.ai.oa.oa.leave.controller;

import com.mdkj.ai.oa.common.api.ApiResponse;
import com.mdkj.ai.oa.oa.leave.dto.CreateLeaveRequest;
import com.mdkj.ai.oa.oa.leave.dto.LeaveResponse;
import com.mdkj.ai.oa.oa.leave.service.LeaveService;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/oa/leaves")
public class LeaveController {

    private final LeaveService leaveService;

    public LeaveController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    @PostMapping
    public ApiResponse<LeaveResponse> create(
            @Valid @RequestBody CreateLeaveRequest request,
            @RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        return ApiResponse.ok(leaveService.create(request, authorization));
    }

    @GetMapping
    public ApiResponse<List<LeaveResponse>> list() {
        return ApiResponse.ok(leaveService.list());
    }
}
