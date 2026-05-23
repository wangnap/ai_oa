package com.mdkj.ai.oa.ai.memory;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mdkj.ai.oa.user.entity.UserEntity;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingStore;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class OfficeMemoryService {

    private static final int VECTOR_RECALL_LIMIT = 6;
    private static final int LINK_EXPAND_LIMIT = 8;
    private static final int RELATION_CANDIDATE_LIMIT = 5;

    private final MemoryNoteMapper memoryNoteMapper;
    private final MemoryLinkMapper memoryLinkMapper;
    private final MemoryAssistant memoryAssistant;
    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore<TextSegment> embeddingStore;

    public OfficeMemoryService(
            MemoryNoteMapper memoryNoteMapper,
            MemoryLinkMapper memoryLinkMapper,
            MemoryAssistant memoryAssistant,
            EmbeddingModel embeddingModel,
            EmbeddingStore<TextSegment> embeddingStore
    ) {
        this.memoryNoteMapper = memoryNoteMapper;
        this.memoryLinkMapper = memoryLinkMapper;
        this.memoryAssistant = memoryAssistant;
        this.embeddingModel = embeddingModel;
        this.embeddingStore = embeddingStore;
    }

    public String recall(UserEntity user, String message, String intent) {
        List<MemoryNoteEntity> vectorNotes = searchVectorNotes(user, message, VECTOR_RECALL_LIMIT);
        List<MemoryNoteEntity> expandedNotes = expandLinkedNotes(user, vectorNotes);
        List<MemoryNoteEntity> fallbackNotes = loadRecentBizNotes(user, normalizeBizType(intent), 4);

        Map<Long, MemoryNoteEntity> candidates = new LinkedHashMap<>();
        addNotes(candidates, vectorNotes);
        addNotes(candidates, expandedNotes);
        addNotes(candidates, fallbackNotes);

        String candidateText = candidates.values().stream()
                .filter(note -> "ACTIVE".equals(note.getStatus()))
                .limit(12)
                .map(this::noteContext)
                .collect(Collectors.joining("\n"));
        if (candidateText.trim().isEmpty()) {
            return "暂无可用长期记忆。";
        }

        try {
            String compressed = memoryAssistant.compressRecall(message, candidateText);
            return compressed == null || compressed.trim().isEmpty() ? candidateText : compressed.trim();
        } catch (RuntimeException exception) {
            return candidates.values().stream()
                    .limit(8)
                    .map(note -> "- " + note.getSummary())
                    .collect(Collectors.joining("\n"));
        }
    }

    @Transactional
    public void remember(UserEntity user, String message, String answer, String intent) {
        String normalized = message == null ? "" : message.trim();
        if (normalized.isEmpty() || !shouldRemember(normalized, answer, intent)) {
            return;
        }

        String bizType = normalizeBizType(intent);
        List<MemoryNoteEntity> relatedNotes = searchVectorNotes(user, normalized, RELATION_CANDIDATE_LIMIT);
        String noteDraft = createNoteDraft(bizType, normalized, answer);

        MemoryNoteEntity newNote = parseNoteDraft(noteDraft);
        newNote.setTenantId(user.getTenantId());
        newNote.setUserId(user.getId());
        newNote.setBizType(bizType);
        newNote.setOriginalText(normalized);
        newNote.setStatus("ACTIVE");
        memoryNoteMapper.insert(newNote);

        String vectorId = saveVector(user, newNote);
        if (vectorId != null) {
            newNote.setVectorId(vectorId);
            memoryNoteMapper.updateById(newNote);
        }

        for (MemoryNoteEntity oldNote : relatedNotes) {
            if (oldNote.getId().equals(newNote.getId())) {
                continue;
            }
            RelationDecision decision = judgeRelation(newNote, oldNote);
            if (!decision.shouldLink()) {
                continue;
            }
            saveLink(user, newNote.getId(), oldNote.getId(), decision);
            evolveOldNote(oldNote, decision);
        }
    }

    private List<MemoryNoteEntity> searchVectorNotes(UserEntity user, String message, int limit) {
        try {
            Embedding queryEmbedding = embeddingModel.embed(message).content();
            EmbeddingSearchRequest request = EmbeddingSearchRequest.builder()
                    .queryEmbedding(queryEmbedding)
                    .maxResults(limit)
                    .minScore(0.62)
                    .build();
            List<Long> noteIds = embeddingStore.search(request).matches()
                    .stream()
                    .filter(match -> isCurrentUserMemory(match, user))
                    .sorted(Comparator.comparing(EmbeddingMatch<TextSegment>::score).reversed())
                    .map(match -> match.embedded().metadata().getLong("note_id"))
                    .filter(id -> id != null)
                    .distinct()
                    .collect(Collectors.toList());
            return loadNotesByIds(noteIds);
        } catch (RuntimeException exception) {
            return new ArrayList<>();
        }
    }

    private List<MemoryNoteEntity> expandLinkedNotes(UserEntity user, List<MemoryNoteEntity> seedNotes) {
        if (seedNotes.isEmpty()) {
            return new ArrayList<>();
        }
        Set<Long> seedIds = seedNotes.stream().map(MemoryNoteEntity::getId).collect(Collectors.toCollection(LinkedHashSet::new));
        List<MemoryLinkEntity> links = memoryLinkMapper.selectList(new LambdaQueryWrapper<MemoryLinkEntity>()
                .eq(MemoryLinkEntity::getUserId, user.getId())
                .and(wrapper -> wrapper.in(MemoryLinkEntity::getSourceNoteId, seedIds)
                        .or()
                        .in(MemoryLinkEntity::getTargetNoteId, seedIds))
                .orderByDesc(MemoryLinkEntity::getWeight)
                .last("LIMIT " + LINK_EXPAND_LIMIT));
        List<Long> linkedIds = new ArrayList<>();
        for (MemoryLinkEntity link : links) {
            if (!seedIds.contains(link.getSourceNoteId())) {
                linkedIds.add(link.getSourceNoteId());
            }
            if (!seedIds.contains(link.getTargetNoteId())) {
                linkedIds.add(link.getTargetNoteId());
            }
        }
        return loadNotesByIds(linkedIds);
    }

    private List<MemoryNoteEntity> loadRecentBizNotes(UserEntity user, String bizType, int limit) {
        LambdaQueryWrapper<MemoryNoteEntity> wrapper = new LambdaQueryWrapper<MemoryNoteEntity>()
                .eq(MemoryNoteEntity::getUserId, user.getId())
                .eq(MemoryNoteEntity::getTenantId, user.getTenantId())
                .eq(MemoryNoteEntity::getStatus, "ACTIVE")
                .orderByDesc(MemoryNoteEntity::getConfidence)
                .orderByDesc(MemoryNoteEntity::getUpdatedAt)
                .last("LIMIT " + limit);
        if (!"GENERAL".equals(bizType)) {
            wrapper.and(query -> query.eq(MemoryNoteEntity::getBizType, bizType)
                    .or()
                    .eq(MemoryNoteEntity::getBizType, "GENERAL"));
        }
        return memoryNoteMapper.selectList(wrapper);
    }

    private List<MemoryNoteEntity> loadNotesByIds(List<Long> noteIds) {
        List<Long> distinctIds = noteIds.stream().distinct().collect(Collectors.toList());
        if (distinctIds.isEmpty()) {
            return new ArrayList<>();
        }
        return memoryNoteMapper.selectList(new LambdaQueryWrapper<MemoryNoteEntity>()
                .in(MemoryNoteEntity::getId, distinctIds)
                .eq(MemoryNoteEntity::getStatus, "ACTIVE"));
    }

    private String createNoteDraft(String bizType, String message, String answer) {
        try {
            return memoryAssistant.createNote(bizType, message, answer == null ? "" : answer);
        } catch (RuntimeException exception) {
            return "SUMMARY: " + abbreviate(message, 160)
                    + "\nKEYWORDS: " + bizType
                    + "\nTAGS: " + bizType + ",办公记忆"
                    + "\nCONTEXT: 用户在AI办公助手中的交互记忆"
                    + "\nCONFIDENCE: 0.70";
        }
    }

    private MemoryNoteEntity parseNoteDraft(String draft) {
        Map<String, String> fields = parseFields(draft);
        MemoryNoteEntity note = new MemoryNoteEntity();
        note.setSummary(valueOrDefault(fields.get("SUMMARY"), "办公交互记忆"));
        note.setKeywords(valueOrDefault(fields.get("KEYWORDS"), ""));
        note.setTags(valueOrDefault(fields.get("TAGS"), "办公记忆"));
        note.setContextText(valueOrDefault(fields.get("CONTEXT"), "用户与AI办公助手的长期交互记忆"));
        note.setConfidence(parseConfidence(fields.get("CONFIDENCE"), new BigDecimal("0.75")));
        return note;
    }

    private RelationDecision judgeRelation(MemoryNoteEntity newNote, MemoryNoteEntity oldNote) {
        try {
            String raw = memoryAssistant.judgeRelation(noteContext(newNote), noteContext(oldNote));
            Map<String, String> fields = parseFields(raw);
            return new RelationDecision(
                    valueOrDefault(fields.get("RELATION"), "NONE"),
                    parseConfidence(fields.get("WEIGHT"), new BigDecimal("0.00")),
                    valueOrDefault(fields.get("REASON"), ""),
                    valueOrDefault(fields.get("EVOLVED_OLD_SUMMARY"), "")
            );
        } catch (RuntimeException exception) {
            boolean sameBiz = newNote.getBizType() != null && newNote.getBizType().equals(oldNote.getBizType());
            return new RelationDecision(sameBiz ? "SAME_TOPIC" : "NONE", sameBiz ? new BigDecimal("0.65") : BigDecimal.ZERO, "同一办公场景", "");
        }
    }

    private void saveLink(UserEntity user, Long sourceNoteId, Long targetNoteId, RelationDecision decision) {
        MemoryLinkEntity existing = memoryLinkMapper.selectOne(new LambdaQueryWrapper<MemoryLinkEntity>()
                .eq(MemoryLinkEntity::getSourceNoteId, sourceNoteId)
                .eq(MemoryLinkEntity::getTargetNoteId, targetNoteId)
                .eq(MemoryLinkEntity::getRelationType, decision.relationType)
                .last("LIMIT 1"));
        if (existing != null) {
            return;
        }
        MemoryLinkEntity link = new MemoryLinkEntity();
        link.setTenantId(user.getTenantId());
        link.setUserId(user.getId());
        link.setSourceNoteId(sourceNoteId);
        link.setTargetNoteId(targetNoteId);
        link.setRelationType(decision.relationType);
        link.setReason(decision.reason);
        link.setWeight(decision.weight);
        memoryLinkMapper.insert(link);
    }

    private void evolveOldNote(MemoryNoteEntity oldNote, RelationDecision decision) {
        if (!"UPDATE".equals(decision.relationType) && !"CONFLICT".equals(decision.relationType)) {
            return;
        }
        if (decision.evolvedOldSummary != null && !decision.evolvedOldSummary.trim().isEmpty()) {
            oldNote.setSummary(decision.evolvedOldSummary.trim());
        }
        if ("CONFLICT".equals(decision.relationType)) {
            oldNote.setStatus("UPDATED");
        }
        oldNote.setUpdatedAt(LocalDateTime.now());
        memoryNoteMapper.updateById(oldNote);
    }

    private String saveVector(UserEntity user, MemoryNoteEntity note) {
        try {
            Metadata metadata = new Metadata()
                    .put("source", "office_memory_note")
                    .put("note_id", note.getId())
                    .put("tenant_id", user.getTenantId())
                    .put("user_id", user.getId())
                    .put("biz_type", note.getBizType());
            TextSegment segment = TextSegment.from(noteContext(note), metadata);
            Embedding embedding = embeddingModel.embed(segment).content();
            return embeddingStore.add(embedding, segment);
        } catch (RuntimeException exception) {
            return null;
        }
    }

    private boolean isCurrentUserMemory(EmbeddingMatch<TextSegment> match, UserEntity user) {
        TextSegment segment = match.embedded();
        if (segment == null || segment.metadata() == null) {
            return false;
        }
        return "office_memory_note".equals(segment.metadata().getString("source"))
                && String.valueOf(user.getId()).equals(segment.metadata().getString("user_id"));
    }

    private void addNotes(Map<Long, MemoryNoteEntity> target, List<MemoryNoteEntity> notes) {
        for (MemoryNoteEntity note : notes) {
            if (note.getId() != null) {
                target.putIfAbsent(note.getId(), note);
            }
        }
    }

    private String noteContext(MemoryNoteEntity note) {
        return "NOTE#" + note.getId()
                + " [" + note.getBizType() + "] "
                + "摘要：" + valueOrDefault(note.getSummary(), "")
                + "；关键词：" + valueOrDefault(note.getKeywords(), "")
                + "；标签：" + valueOrDefault(note.getTags(), "")
                + "；上下文：" + valueOrDefault(note.getContextText(), "");
    }

    private boolean shouldRemember(String message, String answer, String intent) {
        if (message.contains("以后") || message.contains("默认") || message.contains("一般") || message.contains("习惯") || message.contains("常用")) {
            return true;
        }
        if (answer != null && (answer.contains("已发起") || answer.contains("已创建") || answer.contains("已发布"))) {
            return true;
        }
        return intent != null && (
                intent.startsWith("LEAVE")
                        || intent.startsWith("REIMBURSEMENT")
                        || intent.startsWith("MEETING")
                        || intent.startsWith("NOTICE")
        );
    }

    private Map<String, String> parseFields(String text) {
        Map<String, String> fields = new LinkedHashMap<>();
        if (text == null) {
            return fields;
        }
        String currentKey = null;
        StringBuilder currentValue = new StringBuilder();
        for (String line : text.split("\\R")) {
            int colonIndex = line.indexOf(':');
            if (colonIndex > 0) {
                if (currentKey != null) {
                    fields.put(currentKey, currentValue.toString().trim());
                }
                currentKey = line.substring(0, colonIndex).trim().toUpperCase();
                currentValue = new StringBuilder(line.substring(colonIndex + 1).trim());
            } else if (currentKey != null) {
                currentValue.append("\n").append(line.trim());
            }
        }
        if (currentKey != null) {
            fields.put(currentKey, currentValue.toString().trim());
        }
        return fields;
    }

    private BigDecimal parseConfidence(String value, BigDecimal fallback) {
        try {
            if (value == null || value.trim().isEmpty()) {
                return fallback;
            }
            BigDecimal parsed = new BigDecimal(value.trim());
            if (parsed.compareTo(BigDecimal.ZERO) < 0) {
                return BigDecimal.ZERO;
            }
            if (parsed.compareTo(BigDecimal.ONE) > 0) {
                return BigDecimal.ONE;
            }
            return parsed;
        } catch (RuntimeException exception) {
            return fallback;
        }
    }

    private String normalizeBizType(String intent) {
        if (intent == null) {
            return "GENERAL";
        }
        if (intent.startsWith("LEAVE")) {
            return "LEAVE";
        }
        if (intent.startsWith("REIMBURSEMENT")) {
            return "REIMBURSEMENT";
        }
        if (intent.startsWith("MEETING")) {
            return "MEETING";
        }
        if (intent.startsWith("NOTICE")) {
            return "NOTICE";
        }
        if (intent.startsWith("TODO")) {
            return "TODO";
        }
        if (intent.startsWith("ORGANIZATION")) {
            return "ORGANIZATION";
        }
        return "GENERAL";
    }

    private String valueOrDefault(String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value.trim();
    }

    private String abbreviate(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength) + "...";
    }

    private static class RelationDecision {
        private final String relationType;
        private final BigDecimal weight;
        private final String reason;
        private final String evolvedOldSummary;

        private RelationDecision(String relationType, BigDecimal weight, String reason, String evolvedOldSummary) {
            this.relationType = relationType;
            this.weight = weight == null ? BigDecimal.ZERO : weight;
            this.reason = reason;
            this.evolvedOldSummary = evolvedOldSummary;
        }

        private boolean shouldLink() {
            return relationType != null
                    && !"NONE".equals(relationType)
                    && weight.compareTo(new BigDecimal("0.55")) >= 0;
        }
    }
}
