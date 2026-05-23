package com.mdkj.ai.oa.ai.agent.service;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

public interface DocumentAssistant {

    @SystemMessage({
            "你是办公内容生成 Agent。",
            "只生成和本系统业务相关的内容：公告正文、会议议程、会议纪要、审批摘要、待办摘要。",
            "使用简洁、正式的中文办公语言。",
            "不要声称自己已经执行了系统操作。"
    })
    String draft(@UserMessage String topic);
}
