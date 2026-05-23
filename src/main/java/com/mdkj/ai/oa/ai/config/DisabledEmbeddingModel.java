package com.mdkj.ai.oa.ai.config;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.output.Response;

import java.util.ArrayList;
import java.util.List;

public class DisabledEmbeddingModel implements EmbeddingModel {

    @Override
    public Response<Embedding> embed(String text) {
        return Response.from(emptyEmbedding());
    }

    @Override
    public Response<List<Embedding>> embedAll(List<TextSegment> textSegments) {
        List<Embedding> embeddings = new ArrayList<>();
        for (int i = 0; i < textSegments.size(); i++) {
            embeddings.add(emptyEmbedding());
        }
        return Response.from(embeddings);
    }

    private Embedding emptyEmbedding() {
        List<Float> vector = new ArrayList<>();
        for (int i = 0; i < 1536; i++) {
            vector.add(0.0f);
        }
        return Embedding.from(vector);
    }
}
