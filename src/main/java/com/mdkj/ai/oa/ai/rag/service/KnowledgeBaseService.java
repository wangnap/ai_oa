package com.mdkj.ai.oa.ai.rag.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mdkj.ai.oa.auth.service.AuthService;
import com.mdkj.ai.oa.ai.rag.dto.KnowledgeDocumentResponse;
import com.mdkj.ai.oa.ai.rag.dto.KnowledgeUploadRequest;
import com.mdkj.ai.oa.ai.rag.dto.RagQueryRequest;
import com.mdkj.ai.oa.ai.rag.dto.RagQueryResponse;
import com.mdkj.ai.oa.ai.rag.entity.KnowledgeChunkEntity;
import com.mdkj.ai.oa.ai.rag.entity.KnowledgeDocumentEntity;
import com.mdkj.ai.oa.ai.rag.mapper.KnowledgeChunkMapper;
import com.mdkj.ai.oa.ai.rag.mapper.KnowledgeDocumentMapper;
import com.mdkj.ai.oa.user.entity.UserEntity;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingStore;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class KnowledgeBaseService {

    private static final int CHUNK_SIZE = 500;
    private static final int CHUNK_OVERLAP = 80;

    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore<TextSegment> embeddingStore;
    private final ContentRetriever contentRetriever;
    private final KnowledgeDocumentMapper knowledgeDocumentMapper;
    private final KnowledgeChunkMapper knowledgeChunkMapper;
    private final AuthService authService;
    private final RagRetrievalAssistant ragRetrievalAssistant;

    public KnowledgeBaseService(
            EmbeddingModel embeddingModel,
            EmbeddingStore<TextSegment> embeddingStore,
            ContentRetriever contentRetriever,
            KnowledgeDocumentMapper knowledgeDocumentMapper,
            KnowledgeChunkMapper knowledgeChunkMapper,
            AuthService authService,
            RagRetrievalAssistant ragRetrievalAssistant
    ) {
        this.embeddingModel = embeddingModel;
        this.embeddingStore = embeddingStore;
        this.contentRetriever = contentRetriever;
        this.knowledgeDocumentMapper = knowledgeDocumentMapper;
        this.knowledgeChunkMapper = knowledgeChunkMapper;
        this.authService = authService;
        this.ragRetrievalAssistant = ragRetrievalAssistant;
    }

    @Transactional
    public KnowledgeDocumentResponse upload(KnowledgeUploadRequest request) {
        return upload(request, null);
    }

    @Transactional
    public KnowledgeDocumentResponse upload(KnowledgeUploadRequest request, String authorization) {
        UserEntity user = authService.currentUserEntity(authorization);
        List<String> chunks = split(request.getContent());

        KnowledgeDocumentEntity document = new KnowledgeDocumentEntity();
        document.setTenantId(user.getTenantId());
        document.setTitle(request.getTitle());
        document.setChunkCount(chunks.size());
        document.setCreatedBy(user.getId());
        knowledgeDocumentMapper.insert(document);

        for (int i = 0; i < chunks.size(); i++) {
            String chunk = chunks.get(i);
            Metadata metadata = new Metadata()
                    .put("document_id", String.valueOf(document.getId()))
                    .put("tenant_id", String.valueOf(user.getTenantId()))
                    .put("title", request.getTitle())
                    .put("chunk_no", String.valueOf(i));
            TextSegment segment = TextSegment.from(chunk, metadata);
            Embedding embedding = embeddingModel.embed(segment).content();
            String vectorId = embeddingStore.add(embedding, segment);

            KnowledgeChunkEntity chunkEntity = new KnowledgeChunkEntity();
            chunkEntity.setDocumentId(document.getId());
            chunkEntity.setTenantId(user.getTenantId());
            chunkEntity.setChunkNo(i);
            chunkEntity.setContent(chunk);
            chunkEntity.setVectorId(vectorId);
            knowledgeChunkMapper.insert(chunkEntity);
        }
        return toResponse(knowledgeDocumentMapper.selectById(document.getId()));
    }

    public RagQueryResponse query(RagQueryRequest request) {
        int topK = request.getTopK() == null ? 3 : request.getTopK();
        List<String> references = advancedRetrieve(request.getQuestion(), topK);
        String answer = references.isEmpty()
                ? "No relevant knowledge chunks were found."
                : "References from advanced RAG pipeline: " + String.join("; ", references);
        return new RagQueryResponse(answer, references);
    }

    public List<KnowledgeDocumentResponse> listDocuments() {
        return knowledgeDocumentMapper.selectList(new LambdaQueryWrapper<KnowledgeDocumentEntity>()
                        .orderByDesc(KnowledgeDocumentEntity::getCreatedAt))
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private List<String> split(String content) {
        String normalized = content == null ? "" : content.replace("\r\n", "\n").trim();
        List<String> chunks = new ArrayList<>();
        int start = 0;
        while (start < normalized.length()) {
            int end = Math.min(start + CHUNK_SIZE, normalized.length());
            chunks.add(normalized.substring(start, end));
            if (end == normalized.length()) {
                break;
            }
            start = Math.max(end - CHUNK_OVERLAP, start + 1);
        }
        return chunks;
    }

    private List<String> advancedRetrieve(String question, int topK) {
        int recallLimit = Math.max(topK * 4, 12);
        String hydeDocument = generateHyde(question);
        List<RetrievalCandidate> vectorCandidates = vectorSearch(hydeDocument, recallLimit);
        List<RetrievalCandidate> keywordCandidates = keywordSearch(question, recallLimit);
        List<RetrievalCandidate> fusedCandidates = rrfFuse(vectorCandidates, keywordCandidates);
        List<RetrievalCandidate> rerankedCandidates = rerank(question, fusedCandidates, topK);

        if (rerankedCandidates.isEmpty()) {
            rerankedCandidates = fusedCandidates.stream().limit(topK).collect(Collectors.toList());
        }
        if (rerankedCandidates.isEmpty()) {
            return searchChunksFromMysql(question, topK);
        }
        return rerankedCandidates.stream()
                .limit(topK)
                .map(RetrievalCandidate::getContent)
                .collect(Collectors.toList());
    }

    private String generateHyde(String question) {
        try {
            String generated = ragRetrievalAssistant.generateHydeDocument(question);
            if (generated != null && !generated.trim().isEmpty()) {
                return generated.trim();
            }
        } catch (RuntimeException ignored) {
            // If LLM is unavailable, use the original question as the dense retrieval query.
        }
        return question;
    }

    private List<RetrievalCandidate> vectorSearch(String queryText, int limit) {
        try {
            Embedding queryEmbedding = embeddingModel.embed(queryText).content();
            EmbeddingSearchRequest searchRequest = EmbeddingSearchRequest.builder()
                    .queryEmbedding(queryEmbedding)
                    .maxResults(limit)
                    .minScore(0.55)
                    .build();
            List<RetrievalCandidate> candidates = new ArrayList<>();
            int rank = 1;
            for (EmbeddingMatch<TextSegment> match : embeddingStore.search(searchRequest).matches()) {
                TextSegment segment = match.embedded();
                if (segment == null) {
                    continue;
                }
                RetrievalCandidate candidate = fromVectorMatch(segment, match.score(), rank++);
                if (candidate != null) {
                    candidates.add(candidate);
                }
            }
            return candidates;
        } catch (RuntimeException exception) {
            return new ArrayList<>();
        }
    }

    private RetrievalCandidate fromVectorMatch(TextSegment segment, Double score, int rank) {
        String documentId = segment.metadata().getString("document_id");
        String chunkNo = segment.metadata().getString("chunk_no");
        String id = documentId == null || chunkNo == null
                ? "vector:" + segment.text().hashCode()
                : "chunk:" + documentId + ":" + chunkNo;
        return new RetrievalCandidate(id, segment.text(), "VECTOR", rank, score == null ? 0.0 : score);
    }

    private List<RetrievalCandidate> keywordSearch(String question, int limit) {
        String keyword = question == null ? "" : question.trim();
        if (keyword.isEmpty()) {
            return new ArrayList<>();
        }
        List<KnowledgeChunkEntity> chunks = knowledgeChunkMapper.selectList(new LambdaQueryWrapper<KnowledgeChunkEntity>()
                .like(KnowledgeChunkEntity::getContent, keyword)
                .orderByDesc(KnowledgeChunkEntity::getCreatedAt)
                .last("LIMIT " + Math.max(limit, 1)));
        List<RetrievalCandidate> candidates = new ArrayList<>();
        for (int i = 0; i < chunks.size(); i++) {
            KnowledgeChunkEntity chunk = chunks.get(i);
            candidates.add(new RetrievalCandidate(
                    candidateId(chunk),
                    chunk.getContent(),
                    "KEYWORD",
                    i + 1,
                    1.0 / (i + 1)
            ));
        }
        return candidates;
    }

    private List<RetrievalCandidate> rrfFuse(List<RetrievalCandidate> vectorCandidates, List<RetrievalCandidate> keywordCandidates) {
        Map<String, RetrievalCandidate> fused = new LinkedHashMap<>();
        addRrfScores(fused, vectorCandidates);
        addRrfScores(fused, keywordCandidates);
        return fused.values().stream()
                .sorted(Comparator.comparing(RetrievalCandidate::getRrfScore).reversed())
                .collect(Collectors.toList());
    }

    private void addRrfScores(Map<String, RetrievalCandidate> fused, List<RetrievalCandidate> candidates) {
        int k = 60;
        for (RetrievalCandidate candidate : candidates) {
            RetrievalCandidate existing = fused.get(candidate.getId());
            if (existing == null) {
                existing = new RetrievalCandidate(candidate.getId(), candidate.getContent(), candidate.getSource(), candidate.getRank(), candidate.getRawScore());
                fused.put(existing.getId(), existing);
            } else {
                existing.addSource(candidate.getSource());
            }
            existing.addRrfScore(1.0 / (k + candidate.getRank()));
        }
    }

    private List<RetrievalCandidate> rerank(String question, List<RetrievalCandidate> candidates, int topK) {
        List<RetrievalCandidate> limited = candidates.stream().limit(Math.max(topK * 3, 8)).collect(Collectors.toList());
        if (limited.isEmpty()) {
            return limited;
        }
        try {
            String promptCandidates = toRerankCandidates(limited);
            String result = ragRetrievalAssistant.rerank(question, promptCandidates, String.valueOf(topK));
            List<Integer> indexes = parseIndexes(result);
            List<RetrievalCandidate> reranked = new ArrayList<>();
            for (Integer index : indexes) {
                int zeroBased = index - 1;
                if (zeroBased >= 0 && zeroBased < limited.size()) {
                    reranked.add(limited.get(zeroBased));
                }
            }
            return reranked;
        } catch (RuntimeException exception) {
            return limited.stream().limit(topK).collect(Collectors.toList());
        }
    }

    private String toRerankCandidates(List<RetrievalCandidate> candidates) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < candidates.size(); i++) {
            builder.append(i + 1)
                    .append(". ")
                    .append(abbreviate(candidates.get(i).getContent(), 420))
                    .append("\n");
        }
        return builder.toString();
    }

    private List<Integer> parseIndexes(String result) {
        List<Integer> indexes = new ArrayList<>();
        if (result == null) {
            return indexes;
        }
        for (String token : result.split("[^0-9]+")) {
            if (token.trim().isEmpty()) {
                continue;
            }
            try {
                indexes.add(Integer.parseInt(token.trim()));
            } catch (NumberFormatException ignored) {
                // Ignore malformed ranking output.
            }
        }
        return indexes.stream().distinct().collect(Collectors.toList());
    }

    private List<String> searchChunksFromMysql(String question, int topK) {
        String keyword = question == null ? "" : question.trim();
        LambdaQueryWrapper<KnowledgeChunkEntity> wrapper = new LambdaQueryWrapper<KnowledgeChunkEntity>()
                .orderByDesc(KnowledgeChunkEntity::getCreatedAt)
                .last("LIMIT " + Math.max(topK, 1));
        if (!keyword.isEmpty()) {
            wrapper.like(KnowledgeChunkEntity::getContent, keyword);
        }
        return knowledgeChunkMapper.selectList(wrapper)
                .stream()
                .map(KnowledgeChunkEntity::getContent)
                .collect(Collectors.toList());
    }

    private String candidateId(KnowledgeChunkEntity chunk) {
        return "chunk:" + chunk.getDocumentId() + ":" + chunk.getChunkNo();
    }

    private String abbreviate(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength) + "...";
    }

    private KnowledgeDocumentResponse toResponse(KnowledgeDocumentEntity document) {
        return new KnowledgeDocumentResponse(
                document.getId(),
                document.getTitle(),
                document.getChunkCount() == null ? 0 : document.getChunkCount(),
                document.getCreatedAt()
        );
    }

    private static class RetrievalCandidate {
        private final String id;
        private final String content;
        private String source;
        private final int rank;
        private final double rawScore;
        private double rrfScore;

        private RetrievalCandidate(String id, String content, String source, int rank, double rawScore) {
            this.id = id;
            this.content = content;
            this.source = source;
            this.rank = rank;
            this.rawScore = rawScore;
        }

        private String getId() {
            return id;
        }

        private String getContent() {
            return content;
        }

        private String getSource() {
            return source;
        }

        private int getRank() {
            return rank;
        }

        private double getRawScore() {
            return rawScore;
        }

        private double getRrfScore() {
            return rrfScore;
        }

        private void addRrfScore(double score) {
            this.rrfScore += score;
        }

        private void addSource(String source) {
            if (!this.source.contains(source)) {
                this.source = this.source + "+" + source;
            }
        }
    }
}
