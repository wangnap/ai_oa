package com.mdkj.ai.oa.user.dto;

import javax.validation.constraints.NotBlank;

public class UpdateDepartmentRequest {
    @NotBlank
    private String name;
    private Long parentId;
    private Long managerUserId;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
    public Long getManagerUserId() { return managerUserId; }
    public void setManagerUserId(Long managerUserId) { this.managerUserId = managerUserId; }
}
