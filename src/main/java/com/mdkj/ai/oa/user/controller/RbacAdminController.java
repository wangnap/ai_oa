package com.mdkj.ai.oa.user.controller;

import com.mdkj.ai.oa.common.api.ApiResponse;
import com.mdkj.ai.oa.user.dto.ChangePasswordRequest;
import com.mdkj.ai.oa.user.dto.CreateRoleRequest;
import com.mdkj.ai.oa.user.dto.CreateUserRequest;
import com.mdkj.ai.oa.user.dto.PermissionResponse;
import com.mdkj.ai.oa.user.dto.RoleResponse;
import com.mdkj.ai.oa.user.dto.UpdateRoleRequest;
import com.mdkj.ai.oa.user.dto.UpdateUserRequest;
import com.mdkj.ai.oa.user.dto.UserResponse;
import com.mdkj.ai.oa.user.service.RbacService;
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
@RequestMapping("/api/admin")
public class RbacAdminController {

    private final RbacService rbacService;

    public RbacAdminController(RbacService rbacService) {
        this.rbacService = rbacService;
    }

    @GetMapping("/users")
    public ApiResponse<List<UserResponse>> users() {
        return ApiResponse.ok(rbacService.listUsers());
    }

    @PostMapping("/users")
    public ApiResponse<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        return ApiResponse.ok(rbacService.createUser(request));
    }

    @PutMapping("/users/{id}")
    public ApiResponse<UserResponse> updateUser(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest request) {
        return ApiResponse.ok(rbacService.updateUser(id, request));
    }

    @PutMapping("/users/{id}/password")
    public ApiResponse<Void> changePassword(@PathVariable Long id, @Valid @RequestBody ChangePasswordRequest request) {
        rbacService.changePassword(id, request);
        return ApiResponse.ok();
    }

    @DeleteMapping("/users/{id}")
    public ApiResponse<Void> deleteUser(@PathVariable Long id) {
        rbacService.deleteUser(id);
        return ApiResponse.ok();
    }

    @GetMapping("/roles")
    public ApiResponse<List<RoleResponse>> roles() {
        return ApiResponse.ok(rbacService.listRoles());
    }

    @PostMapping("/roles")
    public ApiResponse<RoleResponse> createRole(@Valid @RequestBody CreateRoleRequest request) {
        return ApiResponse.ok(rbacService.createRole(request));
    }

    @PutMapping("/roles/{id}")
    public ApiResponse<RoleResponse> updateRole(@PathVariable Long id, @Valid @RequestBody UpdateRoleRequest request) {
        return ApiResponse.ok(rbacService.updateRole(id, request));
    }

    @DeleteMapping("/roles/{id}")
    public ApiResponse<Void> deleteRole(@PathVariable Long id) {
        rbacService.deleteRole(id);
        return ApiResponse.ok();
    }

    @GetMapping("/permissions")
    public ApiResponse<List<PermissionResponse>> permissions() {
        return ApiResponse.ok(rbacService.listPermissions());
    }
}
