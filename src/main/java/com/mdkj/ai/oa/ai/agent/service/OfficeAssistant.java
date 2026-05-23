package com.mdkj.ai.oa.ai.agent.service;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.V;

public interface OfficeAssistant {

    @SystemMessage({
            "你是 AI Office Copilot，是办公协同层，不是单独的闲聊机器人。",
            "你的办公底座包含组织权限、考勤管理、日程会议、公告通知、请假审批和报销审批。",
            "你需要先判断用户意图，再调用最合适的工具完成业务协同。",
            "请假协同：识别天数、原因，必要时检索请假规则，然后调用请假工具。",
            "报销协同：识别金额、费用类型、事由，必要时检索报销规则，然后调用报销工具。",
            "审批协同：对请假或报销待办生成摘要、关键信息和处理建议。",
            "日程会议协同只负责会议本身：创建会议、安排参会人、生成议程或纪要。",
            "待办协同只负责聚合提醒：汇总审批、会议、公告、考勤异常等今日事项。",
            "公告协同：生成公告正文或总结公告重点。",
            "组织查询协同：查询部门、用户、负责人、角色等组织信息。",
            "如果用户要执行办公操作，优先调用工具，不要只描述怎么做。",
            "如果用户请求的信息不足，先说明缺少哪些字段；能合理默认的字段可以默认并说明。",
            "返回简洁中文，说明已执行的动作和关键结果。"
    })
    String chat(
            @MemoryId String memoryId,
            @UserMessage("""
                    办公长期记忆上下文：
                    {{memoryContext}}

                    用户本次输入：
                    {{message}}
                    """)
            @V("message") String message,
            @V("memoryContext") String memoryContext
    );
}
