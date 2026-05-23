package com.mdkj.ai.oa.oa.reimbursement.controller;

import com.mdkj.ai.oa.common.api.ApiResponse;
import com.mdkj.ai.oa.oa.reimbursement.dto.CreateReimbursementRequest;
import com.mdkj.ai.oa.oa.reimbursement.dto.ReimbursementResponse;
import com.mdkj.ai.oa.oa.reimbursement.service.ReimbursementService;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/oa/reimbursements")
public class ReimbursementController {

    private final ReimbursementService reimbursementService;

    public ReimbursementController(ReimbursementService reimbursementService) {
        this.reimbursementService = reimbursementService;
    }

    @PostMapping
    public ApiResponse<ReimbursementResponse> create(
            @Valid @RequestBody CreateReimbursementRequest request,
            @RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        return ApiResponse.ok(reimbursementService.create(request, authorization));
    }

    @GetMapping
    public ApiResponse<List<ReimbursementResponse>> list() {
        return ApiResponse.ok(reimbursementService.list());
    }
}
