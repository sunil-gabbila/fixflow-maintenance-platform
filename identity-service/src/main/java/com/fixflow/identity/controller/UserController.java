package com.fixflow.identity.controller;

import com.fixflow.identity.constant.ApiConstants;
import com.fixflow.identity.constant.PaginationConstants;
import com.fixflow.identity.dto.request.UpdateUserRequest;
import com.fixflow.identity.dto.response.ApiResponse;
import com.fixflow.identity.dto.response.PageResponse;
import com.fixflow.identity.dto.response.UserResponse;
import com.fixflow.identity.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id) {
        log.debug("Received request to fetch user {}", id);
        UserResponse userResponse = userService.getUserById(id);
        ApiResponse<UserResponse> response = ApiResponse.success(ApiConstants.USER_FETCHED_SUCCESSFULLY, userResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> getAllUsers(
            @RequestParam(value = PaginationConstants.PAGE_PARAM, defaultValue = PaginationConstants.DEFAULT_PAGE) int page,
            @RequestParam(value = PaginationConstants.SIZE_PARAM, defaultValue = PaginationConstants.DEFAULT_SIZE) int size) {
        log.debug("Received request to fetch users page {} with size {}", page, size);
        PageResponse<UserResponse> pageResponse = userService.getUsers(page, size);
        ApiResponse<PageResponse<UserResponse>> response =
                ApiResponse.success(ApiConstants.USERS_FETCHED_SUCCESSFULLY, pageResponse);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request) {
        log.debug("Received request to update user {}", id);
        UserResponse userResponse = userService.updateUser(id, request);
        ApiResponse<UserResponse> response = ApiResponse.success(ApiConstants.USER_UPDATED_SUCCESSFULLY, userResponse);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        log.debug("Received request to delete user {}", id);
        userService.deleteUser(id);
        ApiResponse<Void> response = ApiResponse.success(ApiConstants.USER_DELETED_SUCCESSFULLY, null);
        return ResponseEntity.ok(response);
    }
}
