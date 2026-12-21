package com.fixflow.identity.service.impl;

import com.fixflow.identity.constant.ErrorConstants;
import com.fixflow.identity.constant.PaginationConstants;
import com.fixflow.identity.constant.SecurityConstants;
import com.fixflow.identity.dto.request.RegisterRequest;
import com.fixflow.identity.dto.request.UpdateUserRequest;
import com.fixflow.identity.dto.response.PageResponse;
import com.fixflow.identity.dto.response.UserResponse;
import com.fixflow.identity.entity.Role;
import com.fixflow.identity.entity.User;
import com.fixflow.identity.enums.RoleName;
import com.fixflow.identity.exception.DuplicateResourceException;
import com.fixflow.identity.exception.ResourceNotFoundException;
import com.fixflow.identity.repository.RoleRepository;
import com.fixflow.identity.repository.UserRepository;
import com.fixflow.identity.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();

        log.info("Attempting to register user with email: {}", normalizedEmail);

        if (userRepository.existsByEmail(normalizedEmail)) {
            log.warn("Registration failed. Email already exists: {}", normalizedEmail);
            throw new DuplicateResourceException(String.format(ErrorConstants.EMAIL_ALREADY_REGISTERED, normalizedEmail));
        }

        Role customerRole = roleRepository.findByName(RoleName.CUSTOMER)
                .orElseGet(() -> {
                    log.info("Role CUSTOMER not found, initializing role in database");
                    return roleRepository.save(Role.builder().name(RoleName.CUSTOMER).build());
                });

        User user = User.builder()
                .firstName(request.getFirstName().trim())
                .lastName(request.getLastName().trim())
                .email(normalizedEmail)
                .password(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber() != null && !request.getPhoneNumber().isBlank() ? request.getPhoneNumber().trim() : null)
                .roles(new HashSet<>())
                .build();

        user.addRole(customerRole);

        User savedUser = userRepository.save(user);
        log.info("User registered successfully with ID: {}", savedUser.getId());

        return UserResponse.fromEntity(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize(SecurityConstants.OWNER_OR_ADMIN_EXPRESSION)
    public UserResponse getUserById(Long id) {
        log.info("Fetching user with ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("User not found with ID: {}", id);
                    return new ResourceNotFoundException(ErrorConstants.USER_RESOURCE, ErrorConstants.ID_FIELD, id);
                });

        return UserResponse.fromEntity(user);
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize(SecurityConstants.ADMIN_ROLE_EXPRESSION)
    public PageResponse<UserResponse> getUsers(int page, int size) {
        if (page < PaginationConstants.MIN_PAGE) {
            throw new IllegalArgumentException(PaginationConstants.PAGE_NEGATIVE_MESSAGE);
        }
        if (size < PaginationConstants.MIN_SIZE || size > PaginationConstants.MAX_SIZE) {
            throw new IllegalArgumentException(PaginationConstants.SIZE_INVALID_MESSAGE);
        }

        log.info("Fetching users page {} with size {}", page, size);

        Pageable pageable = PageRequest.of(page, size);
        Page<User> pageResult = userRepository.findAll(pageable);

        List<UserResponse> content = pageResult.getContent().stream()
                .map(UserResponse::fromEntity)
                .collect(Collectors.toList());

        return PageResponse.<UserResponse>builder()
                .content(content)
                .page(pageResult.getNumber())
                .size(pageResult.getSize())
                .totalElements(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .last(pageResult.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize(SecurityConstants.ADMIN_ROLE_EXPRESSION)
    public List<UserResponse> getAllUsers() {
        log.info("Fetching all users");

        List<User> users = userRepository.findAll();
        log.info("Found {} users", users.size());

        return users.stream()
                .map(UserResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    @PreAuthorize(SecurityConstants.OWNER_OR_ADMIN_EXPRESSION)
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        log.info("Updating user with ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("User not found with ID: {}", id);
                    return new ResourceNotFoundException(ErrorConstants.USER_RESOURCE, ErrorConstants.ID_FIELD, id);
                });

        String normalizedEmail = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmailAndIdNot(normalizedEmail, id)) {
            log.warn("Update failed. Email already in use by another user: {}", normalizedEmail);
            throw new DuplicateResourceException(String.format(ErrorConstants.EMAIL_ALREADY_IN_USE, normalizedEmail));
        }

        user.setFirstName(request.getFirstName().trim());
        user.setLastName(request.getLastName().trim());
        user.setEmail(normalizedEmail);
        user.setPhoneNumber(request.getPhoneNumber() != null && !request.getPhoneNumber().isBlank()
                ? request.getPhoneNumber().trim() : null);

        User updatedUser = userRepository.save(user);
        log.info("User updated successfully with ID: {}", updatedUser.getId());

        return UserResponse.fromEntity(updatedUser);
    }

    @Override
    @Transactional
    @PreAuthorize(SecurityConstants.ADMIN_ROLE_EXPRESSION)
    public void deleteUser(Long id) {
        log.info("Deleting user with ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("User not found with ID: {}", id);
                    return new ResourceNotFoundException(ErrorConstants.USER_RESOURCE, ErrorConstants.ID_FIELD, id);
                });

        userRepository.delete(user);
        log.info("User deleted successfully with ID: {}", id);
    }
}
