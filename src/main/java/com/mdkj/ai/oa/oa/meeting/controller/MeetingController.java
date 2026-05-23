package com.mdkj.ai.oa.oa.meeting.controller;

import com.mdkj.ai.oa.common.api.ApiResponse;
import com.mdkj.ai.oa.oa.meeting.dto.CreateMeetingRequest;
import com.mdkj.ai.oa.oa.meeting.dto.MeetingResponse;
import com.mdkj.ai.oa.oa.meeting.service.MeetingService;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/oa/meetings")
public class MeetingController {

    private final MeetingService meetingService;

    public MeetingController(MeetingService meetingService) {
        this.meetingService = meetingService;
    }

    @PostMapping
    public ApiResponse<MeetingResponse> create(
            @Valid @RequestBody CreateMeetingRequest request,
            @RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        return ApiResponse.ok(meetingService.create(request, authorization));
    }

    @GetMapping
    public ApiResponse<List<MeetingResponse>> list() {
        return ApiResponse.ok(meetingService.list());
    }
}
