package com.mdkj.ai.oa.ai.agent.service;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

public interface TaskPlanningAssistant {

    @SystemMessage({
            "你是任务规划 Agent。",
            "将复杂办公需求拆成可执行步骤，重点服务于请假、报销、会议、公告、审批和待办处理。",
            "返回简洁中文要点。"
    })
    String plan(@UserMessage String request);
}
