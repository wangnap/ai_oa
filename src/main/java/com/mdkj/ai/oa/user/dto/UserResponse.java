package com.mdkj.ai.oa.user.dto;

import java.util.List;

public class UserResponse {

    private Long id;
    private String username;
    private String displayName;
    private String departmentName;
    private String role;
    private List<RoleResponse> roles;
    private List<PermissionResponse> permissions;
    private Integer enabled;

    public UserResponse() {
    }

    public UserResponse(Long id, String username, String displayName, String departmentName, String role) {
        this.id = id;
        this.username = username;
        this.displayName = displayName;
        this.departmentName = departmentName;
        this.role = role;
    }

    public UserResponse(Long id, String username, String displayName, String departmentName, String role, List<RoleResponse> roles, List<PermissionResponse> permissions, Integer enabled) {
        this.id = id;
        this.username = username;
        this.displayName = displayName;
        this.departmentName = departmentName;
        this.role = role;
        this.roles = roles;
        this.permissions = permissions;
        this.enabled = enabled;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public List<RoleResponse> getRoles() {
        return roles;
    }

    public void setRoles(List<RoleResponse> roles) {
        this.roles = roles;
    }

    public List<PermissionResponse> getPermissions() {
        return permissions;
    }

    public void setPermissions(List<PermissionResponse> permissions) {
        this.permissions = permissions;
    }

    public Integer getEnabled() {
        return enabled;
    }

    public void setEnabled(Integer enabled) {
        this.enabled = enabled;
    }
}
