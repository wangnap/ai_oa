package com.mdkj.ai.oa.oa.todo.service;

import com.mdkj.ai.oa.auth.service.AuthService;
import com.mdkj.ai.oa.oa.approval.dto.ApprovalTaskResponse;
import com.mdkj.ai.oa.oa.approval.service.ApprovalService;
import com.mdkj.ai.oa.oa.attendance.dto.AttendanceRecordResponse;
import com.mdkj.ai.oa.oa.attendance.service.AttendanceService;
import com.mdkj.ai.oa.oa.meeting.dto.MeetingResponse;
import com.mdkj.ai.oa.oa.meeting.service.MeetingService;
import com.mdkj.ai.oa.oa.notice.dto.NoticeResponse;
import com.mdkj.ai.oa.oa.notice.service.NoticeService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TodoService {

    private final ApprovalService approvalService;
    private final MeetingService meetingService;
    private final NoticeService noticeService;
    private final AttendanceService attendanceService;
    private final AuthService authService;

    public TodoService(ApprovalService approvalService, MeetingService meetingService, NoticeService noticeService, AttendanceService attendanceService, AuthService authService) {
        this.approvalService = approvalService;
        this.meetingService = meetingService;
        this.noticeService = noticeService;
        this.attendanceService = attendanceService;
        this.authService = authService;
    }

    public com.mdkj.ai.oa.oa.todo.dto.TodoSummaryResponse today(String authorization) {
        authService.currentUserEntity(authorization);
        List<ApprovalTaskResponse> approvals = approvalService.todo(authorization);
        List<MeetingResponse> meetings = meetingService.todayMeetings();
        List<NoticeResponse> notices = noticeService.latest(5);
        List<AttendanceRecordResponse> attendanceRecords = attendanceService.myRecords(authorization);

        List<com.mdkj.ai.oa.oa.todo.dto.TodoItemResponse> items = new ArrayList<>();
        for (ApprovalTaskResponse approval : approvals) {
            String businessName = "REIMBURSEMENT".equals(approval.getBusinessType()) ? "报销审批" : "请假审批";
            items.add(new com.mdkj.ai.oa.oa.todo.dto.TodoItemResponse(
                    "APPROVAL",
                    businessName + "待处理",
                    approval.getTaskName(),
                    null,
                    "HIGH"
            ));
        }
        for (MeetingResponse meeting : meetings) {
            items.add(new com.mdkj.ai.oa.oa.todo.dto.TodoItemResponse(
                    "MEETING",
                    meeting.getTitle(),
                    meeting.getLocation() == null ? meeting.getParticipants() : meeting.getLocation() + " / " + meeting.getParticipants(),
                    meeting.getStartTime(),
                    "NORMAL"
            ));
        }
        for (NoticeResponse notice : notices) {
            items.add(new com.mdkj.ai.oa.oa.todo.dto.TodoItemResponse(
                    "NOTICE",
                    notice.getTitle(),
                    notice.getScope(),
                    notice.getCreatedAt(),
                    "LOW"
            ));
        }

        int attendanceExceptionCount = (int) attendanceRecords.stream()
                .filter(record -> !"NORMAL".equals(record.getStatus()))
                .count();
        return new com.mdkj.ai.oa.oa.todo.dto.TodoSummaryResponse(
                approvals.size(),
                meetings.size(),
                notices.size(),
                attendanceExceptionCount,
                items
        );
    }
}
