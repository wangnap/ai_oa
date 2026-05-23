package com.mdkj.ai.oa.user.dto;

public class DepartmentResponse {

    private Long id;
    private String name;
    private Long parentId;
    private String manager;

    public DepartmentResponse() {
    }

    public DepartmentResponse(Long id, String name, Long parentId, String manager) {
        this.id = id;
        this.name = name;
        this.parentId = parentId;
        this.manager = manager;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getManager() {
        return manager;
    }

    public void setManager(String manager) {
        this.manager = manager;
    }
}
