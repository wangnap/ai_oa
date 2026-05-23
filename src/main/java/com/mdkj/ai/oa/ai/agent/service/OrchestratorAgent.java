package com.mdkj.ai.oa.ai.agent.service;

import com.mdkj.ai.oa.ai.memory.OfficeMemoryService;
import com.mdkj.ai.oa.ai.chat.dto.ChatResponse;
import com.mdkj.ai.oa.auth.service.AuthService;
import com.mdkj.ai.oa.user.entity.UserEntity;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import org.springframework.stereotype.Service;

@Service
public class OrchestratorAgent {

    private final OfficeAssistant officeAssistant;
    private final ReactTraceRecorder traceRecorder;
    private final AuthService authService;
    private final OfficeMemoryService officeMemoryService;

    public OrchestratorAgent(
            ChatModel chatModel,
            OfficeToolSet officeToolSet,
            ContentRetriever contentRetriever,
            ReactTraceRecorder traceRecorder,
            ChatMemoryStore chatMemoryStore,
            AuthService authService,
            OfficeMemoryService officeMemoryService
    ) {
        this.traceRecorder = traceRecorder;
        this.authService = authService;
        this.officeMemoryService = officeMemoryService;
        this.officeAssistant = AiServices.builder(OfficeAssistant.class)
                .chatModel(chatModel)
                .chatMemoryProvider(memoryId -> MessageWindowChatMemory.builder()
                        .id(memoryId)
                        .maxMessages(20)
                        .chatMemoryStore(chatMemoryStore)
                        .build())
                .tools(officeToolSet)
                .contentRetriever(contentRetriever)
                .maxToolCallingRoundTrips(5)
                .build();
    }

    public ChatResponse handle(String message, String authorization) {
        traceRecorder.clear();
        UserEntity currentUser = authService.currentUserEntity(authorization);
        String memoryId = "tenant:" + currentUser.getTenantId() + ":user:" + currentUser.getId();
        String intent = classifyIntent(message);
        traceRecorder.add("INTENT", "Orchestrator Agent", "识别用户意图：" + intent);
        String memoryContext = officeMemoryService.recall(currentUser, message, intent);
        traceRecorder.add("ACTION", "Memory Agent", "召回用户短期会话记忆和长期办公记忆。");
        traceRecorder.add("OBSERVATION", "Memory Agent", memoryContext);
        traceRecorder.add("ACTION", "Orchestrator Agent", "交给 LangChain4j AiServices 执行，允许调用 RAG 检索和办公业务工具。");
        try {
            String answer = officeAssistant.chat(memoryId, message, memoryContext);
            traceRecorder.add("FINAL", "Orchestrator Agent", answer);
            officeMemoryService.remember(currentUser, message, answer, intent);
            return new ChatResponse("Orchestrator Agent", intent, answer, answer, traceRecorder.snapshot());
        } catch (RuntimeException ex) {
            traceRecorder.add("OBSERVATION", "Orchestrator Agent", "AI 协同执行失败：" + ex.getMessage());
            throw ex;
        } finally {
            traceRecorder.clear();
        }
    }

    private String classifyIntent(String message) {
        if (message == null || message.trim().isEmpty()) {
            return "UNKNOWN";
        }
        String text = message.toLowerCase();
        if (containsAny(text, "请假", "休假", "调休", "年假", "病假")) {
            return "LEAVE_COLLABORATION";
        }
        if (containsAny(text, "报销", "费用", "发票", "餐饮", "交通", "住宿", "差旅")) {
            return "REIMBURSEMENT_COLLABORATION";
        }
        if (containsAny(text, "会议", "日程", "评审会", "开会", "参会")) {
            return "MEETING_COLLABORATION";
        }
        if (containsAny(text, "公告", "通知", "发布")) {
            return "NOTICE_COLLABORATION";
        }
        if (containsAny(text, "待办", "今天要做", "今日事项", "汇总")) {
            return "TODO_COLLABORATION";
        }
        if (containsAny(text, "部门", "负责人", "组织", "角色", "权限", "员工")) {
            return "ORGANIZATION_QUERY";
        }
        if (containsAny(text, "制度", "规则", "流程", "标准", "要求")) {
            return "RAG_RULE_AUGMENTATION";
        }
        if (containsAny(text, "生成", "草稿", "摘要", "纪要", "议程")) {
            return "DOCUMENT_GENERATION";
        }
        return "OFFICE_COLLABORATION";
    }

    private boolean containsAny(String text, String... keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }
}
