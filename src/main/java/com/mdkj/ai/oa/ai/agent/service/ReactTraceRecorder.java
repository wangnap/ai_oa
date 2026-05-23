package com.mdkj.ai.oa.ai.agent.service;

import com.mdkj.ai.oa.ai.chat.dto.ReactStepResponse;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ReactTraceRecorder {

    private final ThreadLocal<List<ReactStepResponse>> steps = ThreadLocal.withInitial(ArrayList::new);

    public void add(String type, String agent, String content) {
        steps.get().add(new ReactStepResponse(type, agent, content));
    }

    public List<ReactStepResponse> snapshot() {
        return new ArrayList<>(steps.get());
    }

    public void clear() {
        steps.remove();
    }
}
