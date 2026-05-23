package com.mdkj.ai.oa.ai.chat.dto;

import java.util.List;

public class ChatResponse {

    private String agent;
    private String intent;
    private String answer;
    private Object result;
    private List<ReactStepResponse> trace;

    public ChatResponse() {
    }

    public ChatResponse(String agent, String intent, String answer, Object result) {
        this.agent = agent;
        this.intent = intent;
        this.answer = answer;
        this.result = result;
    }

    public ChatResponse(String agent, String intent, String answer, Object result, List<ReactStepResponse> trace) {
        this.agent = agent;
        this.intent = intent;
        this.answer = answer;
        this.result = result;
        this.trace = trace;
    }

    public String getAgent() {
        return agent;
    }

    public void setAgent(String agent) {
        this.agent = agent;
    }

    public String getIntent() {
        return intent;
    }

    public void setIntent(String intent) {
        this.intent = intent;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public Object getResult() {
        return result;
    }

    public void setResult(Object result) {
        this.result = result;
    }

    public List<ReactStepResponse> getTrace() {
        return trace;
    }

    public void setTrace(List<ReactStepResponse> trace) {
        this.trace = trace;
    }
}
