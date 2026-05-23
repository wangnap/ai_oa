package com.mdkj.ai.oa.ai.rag.config;

public class MilvusConnectionDescriptor {

    private final boolean enabled;
    private final String uri;
    private final String databaseName;
    private final String collectionName;
    private final int embeddingDimension;

    public MilvusConnectionDescriptor(boolean enabled, String uri, String databaseName, String collectionName, int embeddingDimension) {
        this.enabled = enabled;
        this.uri = uri;
        this.databaseName = databaseName;
        this.collectionName = collectionName;
        this.embeddingDimension = embeddingDimension;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public String getUri() {
        return uri;
    }

    public String getDatabaseName() {
        return databaseName;
    }

    public String getCollectionName() {
        return collectionName;
    }

    public int getEmbeddingDimension() {
        return embeddingDimension;
    }
}
