package com.mdkj.ai.oa.oa.notice.dto;

import javax.validation.constraints.NotBlank;

public class CreateNoticeRequest {

    @NotBlank(message = "公告标题不能为空")
    private String title;

    @NotBlank(message = "公告内容不能为空")
    private String content;

    private String scope;

    public CreateNoticeRequest() {
    }

    public CreateNoticeRequest(String title, String content, String scope) {
        this.title = title;
        this.content = content;
        this.scope = scope;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getScope() {
        return scope;
    }

    public void setScope(String scope) {
        this.scope = scope;
    }
}
