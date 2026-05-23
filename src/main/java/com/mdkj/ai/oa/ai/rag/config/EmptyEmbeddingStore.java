package com.mdkj.ai.oa.ai.rag.config;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.filter.Filter;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class EmptyEmbeddingStore<Embedded> implements EmbeddingStore<Embedded> {

    @Override
    public String add(Embedding embedding) {
        return null;
    }

    @Override
    public void add(String id, Embedding embedding) {
    }

    @Override
    public String add(Embedding embedding, Embedded embedded) {
        return null;
    }

    @Override
    public List<String> addAll(List<Embedding> embeddings) {
        return Collections.emptyList();
    }

    @Override
    public void addAll(List<String> ids, List<Embedding> embeddings, List<Embedded> embedded) {
    }

    @Override
    public void removeAll(Collection<String> ids) {
    }

    @Override
    public void removeAll(Filter filter) {
    }

    @Override
    public void removeAll() {
    }

    @Override
    public EmbeddingSearchResult<Embedded> search(EmbeddingSearchRequest request) {
        return new EmbeddingSearchResult<Embedded>(Collections.<EmbeddingMatch<Embedded>>emptyList());
    }
}
