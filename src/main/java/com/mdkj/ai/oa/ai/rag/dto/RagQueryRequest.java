package com.mdkj.ai.oa.ai.rag.dto;

import javax.validation.constraints.NotBlank;

public class RagQueryRequest {

    @NotBlank(message = "问题不能为空")
    private String question;
    private Integer topK;

    public RagQueryRequest() {
    }

    public RagQueryRequest(String question, Integer topK) {
        this.question = question;
        this.topK = topK;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public Integer getTopK() {
        return topK;
    }

    public void setTopK(Integer topK) {
        this.topK = topK;
    }
}
