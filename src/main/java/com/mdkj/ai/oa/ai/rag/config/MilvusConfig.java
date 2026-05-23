package com.mdkj.ai.oa.ai.rag.config;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.milvus.MilvusEmbeddingStore;
import io.milvus.param.IndexType;
import io.milvus.param.MetricType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MilvusConfig {

    @Bean
    public EmbeddingStore<TextSegment> embeddingStore(MilvusProperties properties) {
        if (!properties.isEnabled()) {
            return new EmptyEmbeddingStore<>();
        }
        return MilvusEmbeddingStore.builder()
                .uri(properties.getUri())
                .collectionName(properties.getCollectionName())
                .dimension(properties.getEmbeddingDimension())
                .indexType(IndexType.IVF_FLAT)
                .metricType(MetricType.COSINE)
                .build();
    }

    @Bean
    public MilvusConnectionDescriptor milvusConnectionDescriptor(MilvusProperties properties) {
        return new MilvusConnectionDescriptor(
                properties.isEnabled(),
                properties.getUri(),
                properties.getDatabaseName(),
                properties.getCollectionName(),
                properties.getEmbeddingDimension()
        );
    }
}
