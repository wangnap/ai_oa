package com.mdkj.ai.oa.ai.rag.controller;

import com.mdkj.ai.oa.common.api.ApiResponse;
import com.mdkj.ai.oa.ai.rag.dto.KnowledgeDocumentResponse;
import com.mdkj.ai.oa.ai.rag.dto.KnowledgeUploadRequest;
import com.mdkj.ai.oa.ai.rag.dto.RagQueryRequest;
import com.mdkj.ai.oa.ai.rag.dto.RagQueryResponse;
import com.mdkj.ai.oa.ai.rag.service.KnowledgeBaseService;
import com.mdkj.ai.oa.ai.rag.config.MilvusConnectionDescriptor;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rag")
public class KnowledgeBaseController {

    private final KnowledgeBaseService knowledgeBaseService;
    private final MilvusConnectionDescriptor milvusConnectionDescriptor;

    public KnowledgeBaseController(
            KnowledgeBaseService knowledgeBaseService,
            MilvusConnectionDescriptor milvusConnectionDescriptor
    ) {
        this.knowledgeBaseService = knowledgeBaseService;
        this.milvusConnectionDescriptor = milvusConnectionDescriptor;
    }

    @PostMapping("/documents")
    public ApiResponse<KnowledgeDocumentResponse> upload(
            @Valid @RequestBody KnowledgeUploadRequest request,
            @RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        return ApiResponse.ok(knowledgeBaseService.upload(request, authorization));
    }

    @GetMapping("/documents")
    public ApiResponse<List<KnowledgeDocumentResponse>> listDocuments() {
        return ApiResponse.ok(knowledgeBaseService.listDocuments());
    }

    @PostMapping("/query")
    public ApiResponse<RagQueryResponse> query(@Valid @RequestBody RagQueryRequest request) {
        return ApiResponse.ok(knowledgeBaseService.query(request));
    }

    @GetMapping("/milvus/status")
    public ApiResponse<Map<String, String>> milvusStatus() {
        String status = milvusConnectionDescriptor.isEnabled()
                ? "LangChain4j Milvus enabled: " + milvusConnectionDescriptor.getUri() + "/" + milvusConnectionDescriptor.getCollectionName()
                : "Milvus disabled. LangChain4j retrieval falls back to MySQL chunks.";
        return ApiResponse.ok(Map.of("status", status));
    }
}
