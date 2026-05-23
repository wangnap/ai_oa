package com.mdkj.ai.oa.user.dto;

import java.util.List;

public class OrganizationResponse {

    private String tenantName;
    private List<DepartmentResponse> departments;
    private List<UserResponse> users;

    public OrganizationResponse() {
    }

    public OrganizationResponse(String tenantName, List<DepartmentResponse> departments, List<UserResponse> users) {
        this.tenantName = tenantName;
        this.departments = departments;
        this.users = users;
    }

    public String getTenantName() {
        return tenantName;
    }

    public void setTenantName(String tenantName) {
        this.tenantName = tenantName;
    }

    public List<DepartmentResponse> getDepartments() {
        return departments;
    }

    public void setDepartments(List<DepartmentResponse> departments) {
        this.departments = departments;
    }

    public List<UserResponse> getUsers() {
        return users;
    }

    public void setUsers(List<UserResponse> users) {
        this.users = users;
    }
}
