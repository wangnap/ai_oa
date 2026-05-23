package com.mdkj.ai.oa.oa.attendance.controller;

import com.mdkj.ai.oa.common.api.ApiResponse;
import com.mdkj.ai.oa.oa.attendance.dto.AttendanceRecordResponse;
import com.mdkj.ai.oa.oa.attendance.service.AttendanceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/oa/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping("/check-in")
    public ApiResponse<AttendanceRecordResponse> checkIn(@RequestHeader(value = "Authorization", required = false) String authorization) {
        return ApiResponse.ok(attendanceService.checkIn(authorization));
    }

    @PostMapping("/check-out")
    public ApiResponse<AttendanceRecordResponse> checkOut(@RequestHeader(value = "Authorization", required = false) String authorization) {
        return ApiResponse.ok(attendanceService.checkOut(authorization));
    }

    @GetMapping("/records")
    public ApiResponse<List<AttendanceRecordResponse>> records(@RequestHeader(value = "Authorization", required = false) String authorization) {
        return ApiResponse.ok(attendanceService.myRecords(authorization));
    }
}
