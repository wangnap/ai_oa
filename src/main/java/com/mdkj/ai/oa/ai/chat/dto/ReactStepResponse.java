package com.mdkj.ai.oa.ai.chat.dto;

public class ReactStepResponse {

    private String type;
    private String agent;
    private String content;

    public ReactStepResponse() {
    }

    public ReactStepResponse(String type, String agent, String content) {
        this.type = type;
        this.agent = agent;
        this.content = content;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getAgent() {
        return agent;
    }

    public void setAgent(String agent) {
        this.agent = agent;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
