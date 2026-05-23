package com.mdkj.ai.oa.ai.rag.config;

import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.query.Query;

import java.util.Collections;
import java.util.List;

public class DisabledContentRetriever implements ContentRetriever {
    @Override
    public List<Content> retrieve(Query query) {
        return Collections.emptyList();
    }
}
