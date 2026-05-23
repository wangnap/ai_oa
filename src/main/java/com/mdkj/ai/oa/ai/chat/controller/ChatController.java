package com.mdkj.ai.oa.ai.chat.controller;

import com.mdkj.ai.oa.ai.agent.service.OrchestratorAgent;
import com.mdkj.ai.oa.ai.chat.dto.ChatRequest;
import com.mdkj.ai.oa.ai.chat.dto.ChatResponse;
import com.mdkj.ai.oa.common.api.ApiResponse;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class ChatController {

    private final OrchestratorAgent orchestratorAgent;

    public ChatController(OrchestratorAgent orchestratorAgent) {
        this.orchestratorAgent = orchestratorAgent;
    }

    @PostMapping("/chat")
    public ApiResponse<ChatResponse> chat(
            @Valid @RequestBody ChatRequest request,
            @RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        return ApiResponse.ok(orchestratorAgent.handle(request.getMessage(), authorization));
    }
}
