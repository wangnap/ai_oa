package com.mdkj.ai.oa.oa.todo.dto;

import java.util.List;

public class TodoSummaryResponse {

    private int approvalCount;
    private int meetingCount;
    private int noticeCount;
    private int attendanceExceptionCount;
    private List<TodoItemResponse> items;

    public TodoSummaryResponse() {
    }

    public TodoSummaryResponse(int approvalCount, int meetingCount, int noticeCount, int attendanceExceptionCount, List<TodoItemResponse> items) {
        this.approvalCount = approvalCount;
        this.meetingCount = meetingCount;
        this.noticeCount = noticeCount;
        this.attendanceExceptionCount = attendanceExceptionCount;
        this.items = items;
    }

    public int getApprovalCount() {
        return approvalCount;
    }

    public void setApprovalCount(int approvalCount) {
        this.approvalCount = approvalCount;
    }

    public int getMeetingCount() {
        return meetingCount;
    }

    public void setMeetingCount(int meetingCount) {
        this.meetingCount = meetingCount;
    }

    public int getNoticeCount() {
        return noticeCount;
    }

    public void setNoticeCount(int noticeCount) {
        this.noticeCount = noticeCount;
    }

    public int getAttendanceExceptionCount() {
        return attendanceExceptionCount;
    }

    public void setAttendanceExceptionCount(int attendanceExceptionCount) {
        this.attendanceExceptionCount = attendanceExceptionCount;
    }

    public List<TodoItemResponse> getItems() {
        return items;
    }

    public void setItems(List<TodoItemResponse> items) {
        this.items = items;
    }
}
