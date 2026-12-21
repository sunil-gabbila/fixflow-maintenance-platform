package com.fixflow.identity.controller;

import com.fixflow.identity.constant.ApiConstants;
import com.fixflow.identity.dto.request.LoginRequest;
import com.fixflow.identity.dto.request.RegisterRequest;
import com.fixflow.identity.dto.response.ApiResponse;
import com.fixflow.identity.dto.response.LoginResponse;
import com.fixflow.identity.dto.response.UserResponse;
import com.fixflow.identity.service.AuthService;
import com.fixflow.identity.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody RegisterRequest request) {
        log.info("Received registration request");
        UserResponse userResponse = userService.register(request);
        ApiResponse<UserResponse> response = ApiResponse.success(ApiConstants.USER_REGISTERED_SUCCESSFULLY, userResponse);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        log.info("Received login request");
        LoginResponse loginResponse = authService.login(request);
        ApiResponse<LoginResponse> response = ApiResponse.success(ApiConstants.LOGIN_SUCCESSFUL, loginResponse);
        return ResponseEntity.ok(response);
    }
}
