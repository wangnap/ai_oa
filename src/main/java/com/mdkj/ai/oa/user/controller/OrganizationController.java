package com.mdkj.ai.oa.user.controller;

import com.mdkj.ai.oa.common.api.ApiResponse;
import com.mdkj.ai.oa.user.dto.CreateDepartmentRequest;
import com.mdkj.ai.oa.user.dto.DepartmentResponse;
import com.mdkj.ai.oa.user.dto.OrganizationResponse;
import com.mdkj.ai.oa.user.dto.UpdateDepartmentRequest;
import com.mdkj.ai.oa.user.dto.UserResponse;
import com.mdkj.ai.oa.user.service.OrganizationService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/org")
public class OrganizationController {

    private final OrganizationService organizationService;

    public OrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    @GetMapping
    public ApiResponse<OrganizationResponse> organization() {
        return ApiResponse.ok(organizationService.getOrganization());
    }

    @GetMapping("/departments")
    public ApiResponse<List<DepartmentResponse>> departments() {
        return ApiResponse.ok(organizationService.listDepartments());
    }

    @PostMapping("/departments")
    public ApiResponse<DepartmentResponse> createDepartment(@Valid @RequestBody CreateDepartmentRequest request) {
        return ApiResponse.ok(organizationService.createDepartment(request));
    }

    @PutMapping("/departments/{id}")
    public ApiResponse<DepartmentResponse> updateDepartment(@PathVariable Long id, @Valid @RequestBody UpdateDepartmentRequest request) {
        return ApiResponse.ok(organizationService.updateDepartment(id, request));
    }

    @DeleteMapping("/departments/{id}")
    public ApiResponse<Void> deleteDepartment(@PathVariable Long id) {
        organizationService.deleteDepartment(id);
        return ApiResponse.ok();
    }

    @GetMapping("/users")
    public ApiResponse<List<UserResponse>> users() {
        return ApiResponse.ok(organizationService.listUsers());
    }
}
