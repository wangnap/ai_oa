package com.mdkj.ai.oa.auth.controller;

import com.mdkj.ai.oa.auth.dto.LoginRequest;
import com.mdkj.ai.oa.auth.dto.LoginResponse;
import com.mdkj.ai.oa.auth.service.AuthService;
import com.mdkj.ai.oa.common.api.ApiResponse;
import com.mdkj.ai.oa.user.dto.UserResponse;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(authService.login(request));
    }

    @GetMapping("/me")
    public ApiResponse<UserResponse> me(@RequestHeader(value = "Authorization", required = false) String authorization) {
        return ApiResponse.ok(authService.currentUser(authorization));
    }
}
