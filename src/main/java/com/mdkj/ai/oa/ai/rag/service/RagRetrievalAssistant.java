package com.mdkj.ai.oa.ai.rag.service;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface RagRetrievalAssistant {

    @SystemMessage({
            "你是企业办公RAG检索优化助手。",
            "你的任务是根据用户问题生成一段假设性答案文档，用于向量检索。",
            "只输出假设性文档正文，不要输出解释。"
    })
    @UserMessage("""
            用户问题：
            {{question}}

            请生成一段可能出现在企业制度、流程规则、审批说明或办公资料中的假设性文档。
            """)
    String generateHydeDocument(@V("question") String question);

    @SystemMessage({
            "你是企业办公RAG交叉重排序助手。",
            "根据用户问题，从候选片段中选择真正相关的片段，并按相关性从高到低输出。",
            "只输出候选编号，每行一个编号，例如：1",
            "如果没有相关片段，输出空。"
    })
    @UserMessage("""
            用户问题：
            {{question}}

            候选片段：
            {{candidates}}

            请输出相关片段编号，最多{{topK}}个。
            """)
    String rerank(@V("question") String question, @V("candidates") String candidates, @V("topK") String topK);
}
