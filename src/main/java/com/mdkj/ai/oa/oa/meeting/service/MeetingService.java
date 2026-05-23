package com.mdkj.ai.oa.oa.meeting.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mdkj.ai.oa.auth.service.AuthService;
import com.mdkj.ai.oa.common.exception.BizException;
import com.mdkj.ai.oa.oa.meeting.dto.CreateMeetingRequest;
import com.mdkj.ai.oa.oa.meeting.dto.MeetingResponse;
import com.mdkj.ai.oa.oa.meeting.entity.MeetingEntity;
import com.mdkj.ai.oa.oa.meeting.mapper.MeetingMapper;
import com.mdkj.ai.oa.user.entity.UserEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MeetingService {

    private final MeetingMapper meetingMapper;
    private final AuthService authService;

    public MeetingService(MeetingMapper meetingMapper, AuthService authService) {
        this.meetingMapper = meetingMapper;
        this.authService = authService;
    }

    public MeetingResponse create(CreateMeetingRequest request, String authorization) {
        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new BizException("会议结束时间必须晚于开始时间");
        }
        UserEntity user = authService.currentUserEntity(authorization);
        MeetingEntity entity = new MeetingEntity();
        entity.setTenantId(user.getTenantId());
        entity.setCreatorUserId(user.getId());
        entity.setTitle(request.getTitle());
        entity.setDescription(request.getDescription());
        entity.setStartTime(request.getStartTime());
        entity.setEndTime(request.getEndTime());
        entity.setLocation(request.getLocation());
        entity.setParticipants(request.getParticipants());
        entity.setStatus("SCHEDULED");
        meetingMapper.insert(entity);
        return toResponse(meetingMapper.selectById(entity.getId()));
    }

    public List<MeetingResponse> list() {
        return meetingMapper.selectList(new LambdaQueryWrapper<MeetingEntity>()
                        .orderByDesc(MeetingEntity::getStartTime))
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<MeetingResponse> todayMeetings() {
        LocalDate today = LocalDate.now();
        return meetingMapper.selectList(new LambdaQueryWrapper<MeetingEntity>()
                        .ge(MeetingEntity::getStartTime, today.atStartOfDay())
                        .lt(MeetingEntity::getStartTime, today.plusDays(1).atStartOfDay())
                        .orderByAsc(MeetingEntity::getStartTime))
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private MeetingResponse toResponse(MeetingEntity entity) {
        return new MeetingResponse(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getStartTime(),
                entity.getEndTime(),
                entity.getLocation(),
                entity.getParticipants(),
                entity.getStatus(),
                entity.getCreatedAt()
        );
    }
}
