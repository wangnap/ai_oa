package com.mdkj.ai.oa.auth.service;

import com.mdkj.ai.oa.auth.dto.LoginRequest;
import com.mdkj.ai.oa.auth.dto.LoginResponse;
import com.mdkj.ai.oa.common.exception.BizException;
import com.mdkj.ai.oa.user.dto.UserResponse;
import com.mdkj.ai.oa.user.entity.UserEntity;
import com.mdkj.ai.oa.user.mapper.DepartmentMapper;
import com.mdkj.ai.oa.user.service.RbacService;
import com.mdkj.ai.oa.user.service.OrganizationService;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Optional;

@Service
public class AuthService {

    private final OrganizationService organizationService;
    private final DepartmentMapper departmentMapper;
    private final RbacService rbacService;

    public AuthService(OrganizationService organizationService, DepartmentMapper departmentMapper, RbacService rbacService) {
        this.organizationService = organizationService;
        this.departmentMapper = departmentMapper;
        this.rbacService = rbacService;
    }

    public LoginResponse login(LoginRequest request) {
        Optional<UserEntity> user = organizationService.findEntityByUsername(request.getUsername());
        if (!user.isPresent() || !user.get().getPassword().equals(request.getPassword())) {
            throw new BizException(401, "invalid username or password");
        }
        String token = createToken(user.get());
        return new LoginResponse(token, toUserResponse(user.get()));
    }

    public UserResponse currentUser(String authorization) {
        String username = parseUsername(authorization);
        if (username == null) {
            throw new BizException(401, "not logged in");
        }
        UserEntity user = organizationService.findEntityByUsername(username)
                .orElseThrow(() -> new BizException(401, "not logged in"));
        return toUserResponse(user);
    }

    public UserEntity currentUserEntity(String authorization) {
        String username = parseUsername(authorization);
        if (username == null) {
            return systemUser();
        }
        return organizationService.findEntityByUsername(username).orElseGet(this::systemUser);
    }

    private UserEntity systemUser() {
        return organizationService.findEntityByUsername("agent")
                .orElseThrow(() -> new BizException(500, "agent user data not initialized"));
    }

    private UserResponse toUserResponse(UserEntity user) {
        String departmentName = null;
        if (user.getDepartmentId() != null) {
            departmentName = Optional.ofNullable(departmentMapper.selectById(user.getDepartmentId()))
                    .map(department -> department.getName())
                    .orElse(null);
        }
        return rbacService.toUserResponse(user, departmentName);
    }

    private String createToken(UserEntity user) {
        String raw = user.getUsername() + ":" + System.currentTimeMillis();
        return Base64.getUrlEncoder().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
    }

    private String parseUsername(String authorization) {
        String token = parseToken(authorization);
        if (token == null) {
            return null;
        }
        try {
            String raw = new String(Base64.getUrlDecoder().decode(token), StandardCharsets.UTF_8);
            int splitIndex = raw.indexOf(':');
            if (splitIndex <= 0) {
                return null;
            }
            return raw.substring(0, splitIndex);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    private String parseToken(String authorization) {
        if (authorization == null || authorization.trim().isEmpty()) {
            return null;
        }
        if (authorization.startsWith("Bearer ")) {
            return authorization.substring("Bearer ".length());
        }
        return authorization;
    }
}
