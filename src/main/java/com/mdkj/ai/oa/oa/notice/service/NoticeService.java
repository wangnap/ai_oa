package com.mdkj.ai.oa.oa.notice.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mdkj.ai.oa.auth.service.AuthService;
import com.mdkj.ai.oa.oa.notice.dto.CreateNoticeRequest;
import com.mdkj.ai.oa.oa.notice.dto.NoticeResponse;
import com.mdkj.ai.oa.oa.notice.entity.NoticeEntity;
import com.mdkj.ai.oa.oa.notice.mapper.NoticeMapper;
import com.mdkj.ai.oa.user.entity.UserEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class NoticeService {

    private final NoticeMapper noticeMapper;
    private final AuthService authService;

    public NoticeService(NoticeMapper noticeMapper, AuthService authService) {
        this.noticeMapper = noticeMapper;
        this.authService = authService;
    }

    public NoticeResponse create(CreateNoticeRequest request, String authorization) {
        UserEntity user = authService.currentUserEntity(authorization);
        NoticeEntity entity = new NoticeEntity();
        entity.setTenantId(user.getTenantId());
        entity.setPublisherUserId(user.getId());
        entity.setTitle(request.getTitle());
        entity.setContent(request.getContent());
        entity.setScope(request.getScope() == null || request.getScope().trim().isEmpty() ? "全员" : request.getScope());
        entity.setStatus("PUBLISHED");
        noticeMapper.insert(entity);
        return toResponse(noticeMapper.selectById(entity.getId()));
    }

    public List<NoticeResponse> list() {
        return noticeMapper.selectList(new LambdaQueryWrapper<NoticeEntity>()
                        .orderByDesc(NoticeEntity::getCreatedAt))
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<NoticeResponse> latest(int limit) {
        return noticeMapper.selectList(new LambdaQueryWrapper<NoticeEntity>()
                        .eq(NoticeEntity::getStatus, "PUBLISHED")
                        .orderByDesc(NoticeEntity::getCreatedAt)
                        .last("LIMIT " + Math.max(1, limit)))
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private NoticeResponse toResponse(NoticeEntity entity) {
        return new NoticeResponse(
                entity.getId(),
                entity.getTitle(),
                entity.getContent(),
                entity.getScope(),
                entity.getStatus(),
                entity.getCreatedAt()
        );
    }
}
