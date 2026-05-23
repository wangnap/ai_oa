package com.mdkj.ai.oa.oa.attendance.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mdkj.ai.oa.auth.service.AuthService;
import com.mdkj.ai.oa.common.exception.BizException;
import com.mdkj.ai.oa.oa.attendance.dto.AttendanceRecordResponse;
import com.mdkj.ai.oa.oa.attendance.entity.AttendanceRecordEntity;
import com.mdkj.ai.oa.oa.attendance.mapper.AttendanceRecordMapper;
import com.mdkj.ai.oa.user.entity.UserEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AttendanceService {

    private final AttendanceRecordMapper attendanceRecordMapper;
    private final AuthService authService;

    public AttendanceService(AttendanceRecordMapper attendanceRecordMapper, AuthService authService) {
        this.attendanceRecordMapper = attendanceRecordMapper;
        this.authService = authService;
    }

    public AttendanceRecordResponse checkIn(String authorization) {
        UserEntity user = authService.currentUserEntity(authorization);
        AttendanceRecordEntity record = todayRecord(user);
        if (record.getCheckInTime() != null) {
            throw new BizException("今天已经完成上班打卡");
        }
        LocalDateTime now = LocalDateTime.now();
        record.setCheckInTime(now);
        record.setStatus(now.toLocalTime().isAfter(LocalTime.of(9, 30)) ? "LATE" : "NORMAL");
        record.setRemark("上班打卡");
        save(record);
        return toResponse(record);
    }

    public AttendanceRecordResponse checkOut(String authorization) {
        UserEntity user = authService.currentUserEntity(authorization);
        AttendanceRecordEntity record = todayRecord(user);
        if (record.getCheckInTime() == null) {
            throw new BizException("请先完成上班打卡");
        }
        if (record.getCheckOutTime() != null) {
            throw new BizException("今天已经完成下班打卡");
        }
        record.setCheckOutTime(LocalDateTime.now());
        record.setRemark("上下班打卡完成");
        save(record);
        return toResponse(record);
    }

    public List<AttendanceRecordResponse> myRecords(String authorization) {
        UserEntity user = authService.currentUserEntity(authorization);
        return attendanceRecordMapper.selectList(new LambdaQueryWrapper<AttendanceRecordEntity>()
                        .eq(AttendanceRecordEntity::getUserId, user.getId())
                        .orderByDesc(AttendanceRecordEntity::getWorkDate)
                        .last("LIMIT 30"))
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private AttendanceRecordEntity todayRecord(UserEntity user) {
        LocalDate today = LocalDate.now();
        AttendanceRecordEntity record = attendanceRecordMapper.selectOne(new LambdaQueryWrapper<AttendanceRecordEntity>()
                .eq(AttendanceRecordEntity::getUserId, user.getId())
                .eq(AttendanceRecordEntity::getWorkDate, today)
                .last("LIMIT 1"));
        if (record != null) {
            return record;
        }
        record = new AttendanceRecordEntity();
        record.setTenantId(user.getTenantId());
        record.setUserId(user.getId());
        record.setWorkDate(today);
        record.setStatus("NORMAL");
        return record;
    }

    private void save(AttendanceRecordEntity record) {
        if (record.getId() == null) {
            attendanceRecordMapper.insert(record);
        } else {
            attendanceRecordMapper.updateById(record);
        }
    }

    private AttendanceRecordResponse toResponse(AttendanceRecordEntity record) {
        return new AttendanceRecordResponse(
                record.getId(),
                record.getWorkDate(),
                record.getCheckInTime(),
                record.getCheckOutTime(),
                record.getStatus(),
                record.getRemark()
        );
    }
}
