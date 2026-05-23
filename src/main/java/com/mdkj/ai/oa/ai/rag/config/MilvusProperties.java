package com.mdkj.ai.oa.ai.rag.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.milvus")
public class MilvusProperties {

    private boolean enabled;
    private String uri;
    private String token;
    private String databaseName;
    private String collectionName;
    private int embeddingDimension;
    private boolean dropCollectionOnStart;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getUri() {
        return uri;
    }

    public void setUri(String uri) {
        this.uri = uri;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getDatabaseName() {
        return databaseName;
    }

    public void setDatabaseName(String databaseName) {
        this.databaseName = databaseName;
    }

    public String getCollectionName() {
        return collectionName;
    }

    public void setCollectionName(String collectionName) {
        this.collectionName = collectionName;
    }

    public int getEmbeddingDimension() {
        return embeddingDimension;
    }

    public void setEmbeddingDimension(int embeddingDimension) {
        this.embeddingDimension = embeddingDimension;
    }

    public boolean isDropCollectionOnStart() {
        return dropCollectionOnStart;
    }

    public void setDropCollectionOnStart(boolean dropCollectionOnStart) {
        this.dropCollectionOnStart = dropCollectionOnStart;
    }
}
