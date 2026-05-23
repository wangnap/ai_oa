package com.mdkj.ai.oa.ai.config;

import com.mdkj.ai.oa.ai.agent.service.DocumentAssistant;
import com.mdkj.ai.oa.ai.agent.service.TaskPlanningAssistant;
import com.mdkj.ai.oa.ai.memory.MemoryAssistant;
import com.mdkj.ai.oa.ai.rag.config.DisabledContentRetriever;
import com.mdkj.ai.oa.ai.rag.config.MilvusProperties;
import com.mdkj.ai.oa.ai.rag.service.RagRetrievalAssistant;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class LangChain4jConfig {

    @Bean
    public ChatModel chatModel(AiProperties properties) {
        if (!properties.hasApiKey()) {
            return new DisabledChatModel();
        }
        return OpenAiChatModel.builder()
                .baseUrl(properties.getBaseUrl())
                .apiKey(properties.getApiKey())
                .modelName(properties.getChatModel())
                .timeout(Duration.ofSeconds(60))
                .build();
    }

    @Bean
    public EmbeddingModel embeddingModel(AiProperties properties) {
        if (!properties.hasApiKey()) {
            return new DisabledEmbeddingModel();
        }
        return OpenAiEmbeddingModel.builder()
                .baseUrl(properties.getBaseUrl())
                .apiKey(properties.getApiKey())
                .modelName(properties.getEmbeddingModel())
                .timeout(Duration.ofSeconds(60))
                .build();
    }

    @Bean
    public ContentRetriever contentRetriever(
            EmbeddingStore<TextSegment> embeddingStore,
            EmbeddingModel embeddingModel,
            MilvusProperties milvusProperties
    ) {
        if (!milvusProperties.isEnabled()) {
            return new DisabledContentRetriever();
        }
        return new EmbeddingStoreContentRetriever(embeddingStore, embeddingModel, 5, 0.65);
    }

    @Bean
    public DocumentAssistant documentAssistant(ChatModel chatModel) {
        return AiServices.builder(DocumentAssistant.class)
                .chatModel(chatModel)
                .build();
    }

    @Bean
    public TaskPlanningAssistant taskPlanningAssistant(ChatModel chatModel) {
        return AiServices.builder(TaskPlanningAssistant.class)
                .chatModel(chatModel)
                .build();
    }

    @Bean
    public MemoryAssistant memoryAssistant(ChatModel chatModel) {
        return AiServices.builder(MemoryAssistant.class)
                .chatModel(chatModel)
                .build();
    }

    @Bean
    public RagRetrievalAssistant ragRetrievalAssistant(ChatModel chatModel) {
        return AiServices.builder(RagRetrievalAssistant.class)
                .chatModel(chatModel)
                .build();
    }
}
