package com.mdkj.ai.oa.oa.notice.controller;

import com.mdkj.ai.oa.common.api.ApiResponse;
import com.mdkj.ai.oa.oa.notice.dto.CreateNoticeRequest;
import com.mdkj.ai.oa.oa.notice.dto.NoticeResponse;
import com.mdkj.ai.oa.oa.notice.service.NoticeService;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/oa/notices")
public class NoticeController {

    private final NoticeService noticeService;

    public NoticeController(NoticeService noticeService) {
        this.noticeService = noticeService;
    }

    @PostMapping
    public ApiResponse<NoticeResponse> create(
            @Valid @RequestBody CreateNoticeRequest request,
            @RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        return ApiResponse.ok(noticeService.create(request, authorization));
    }

    @GetMapping
    public ApiResponse<List<NoticeResponse>> list() {
        return ApiResponse.ok(noticeService.list());
    }
}
