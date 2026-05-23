package com.mdkj.ai.oa.user.dto;

import javax.validation.constraints.NotBlank;
import java.util.List;

public class CreateRoleRequest {
    @NotBlank(message = "code is required")
    private String code;
    @NotBlank(message = "name is required")
    private String name;
    private String description;
    private List<Long> permissionIds;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public List<Long> getPermissionIds() { return permissionIds; }
    public void setPermissionIds(List<Long> permissionIds) { this.permissionIds = permissionIds; }
}
