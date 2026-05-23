package com.mdkj.ai.oa.ai.memory;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface MemoryAssistant {

    @SystemMessage({
            "你是智能体记忆管理助手，负责把办公对话沉淀成卡片盒式记忆。",
            "只输出简洁中文，禁止输出推理过程。",
            "生成格式必须稳定，便于程序读取。",
            "记忆应该保留可复用事实、偏好、默认习惯、办公上下文和已执行业务结果。"
    })
    @UserMessage("""
            请根据以下交互生成一张记忆卡片，按固定格式输出：
            SUMMARY: 一句话记忆摘要
            KEYWORDS: 逗号分隔关键词
            TAGS: 逗号分隔标签
            CONTEXT: 上下文说明
            CONFIDENCE: 0.00到1.00

            办公场景：{{bizType}}
            用户输入：{{message}}
            AI回复：{{answer}}
            """)
    String createNote(@V("bizType") String bizType, @V("message") String message, @V("answer") String answer);

    @SystemMessage({
            "你是智能体记忆关系判断助手。",
            "判断新记忆和历史记忆是否有关联，关系类型只能是 RELATED、UPDATE、CONFLICT、CAUSE、SAME_TOPIC、NONE。",
            "只输出固定格式，不要解释额外内容。"
    })
    @UserMessage("""
            请判断新记忆和历史记忆的关系，按固定格式输出：
            RELATION: 关系类型
            WEIGHT: 0.00到1.00
            REASON: 一句话原因
            EVOLVED_OLD_SUMMARY: 如果新记忆会更新旧记忆，给出更新后的旧记忆摘要；否则输出空

            新记忆：
            {{newNote}}

            历史记忆：
            {{oldNote}}
            """)
    String judgeRelation(@V("newNote") String newNote, @V("oldNote") String oldNote);

    @SystemMessage({
            "你是智能体记忆召回压缩助手。",
            "从候选记忆中筛选和用户问题真正相关的内容，压缩成可直接放进LLM上下文的短文本。",
            "不要输出无关记忆，不要超过8条。"
    })
    @UserMessage("""
            用户问题：
            {{message}}

            候选记忆：
            {{candidateMemories}}

            请输出精简有效的相关记忆列表。如果没有相关记忆，输出：暂无可用长期记忆。
            """)
    String compressRecall(@V("message") String message, @V("candidateMemories") String candidateMemories);
}
