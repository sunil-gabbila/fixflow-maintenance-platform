package com.fixflow.complaint.service.impl;

import com.fixflow.complaint.constant.ComplaintConstants;
import com.fixflow.complaint.constant.SecurityConstants;
import com.fixflow.complaint.dto.request.CreateComplaintRequest;
import com.fixflow.complaint.dto.request.UpdateComplaintRequest;
import com.fixflow.complaint.dto.response.ComplaintResponse;
import com.fixflow.complaint.dto.response.ComplaintSummaryResponse;
import com.fixflow.complaint.dto.response.PageResponse;
import com.fixflow.complaint.entity.Complaint;
import com.fixflow.complaint.enums.ComplaintCategory;
import com.fixflow.complaint.enums.ComplaintPriority;
import com.fixflow.complaint.enums.ComplaintStatus;
import com.fixflow.complaint.exception.InvalidStatusTransitionException;
import com.fixflow.complaint.exception.ResourceNotFoundException;
import com.fixflow.complaint.repository.ComplaintRepository;
import com.fixflow.complaint.security.AuthenticatedUserProvider;
import com.fixflow.complaint.service.ComplaintService;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Default implementation of {@link ComplaintService} enforcing complaint lifecycle,
 * role and ownership authorization, specification-based filtering, and soft deletion.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ComplaintServiceImpl implements ComplaintService {

    private static final Sort DEFAULT_COMPLAINT_SORT = Sort.by(
            Sort.Order.desc(ComplaintConstants.CREATED_SORT_FIELD),
            Sort.Order.desc(ComplaintConstants.ID_SORT_FIELD)
    );

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private static final Map<ComplaintStatus, Set<ComplaintStatus>> ALLOWED_TRANSITIONS = Map.of(
            ComplaintStatus.OPEN, EnumSet.of(
                    ComplaintStatus.IN_PROGRESS,
                    ComplaintStatus.RESOLVED,
                    ComplaintStatus.REJECTED
            ),
            ComplaintStatus.IN_PROGRESS, EnumSet.of(
                    ComplaintStatus.RESOLVED,
                    ComplaintStatus.REJECTED,
                    ComplaintStatus.OPEN
            ),
            ComplaintStatus.RESOLVED, EnumSet.of(
                    ComplaintStatus.CLOSED,
                    ComplaintStatus.IN_PROGRESS
            ),
            ComplaintStatus.CLOSED, EnumSet.noneOf(ComplaintStatus.class),
            ComplaintStatus.REJECTED, EnumSet.noneOf(ComplaintStatus.class)
    );

    private static final Map<ComplaintStatus, Set<ComplaintStatus>> TECHNICIAN_ALLOWED_TRANSITIONS = Map.of(
            ComplaintStatus.OPEN, EnumSet.of(ComplaintStatus.IN_PROGRESS),
            ComplaintStatus.IN_PROGRESS, EnumSet.of(ComplaintStatus.RESOLVED, ComplaintStatus.OPEN)
    );

    private final ComplaintRepository complaintRepository;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    @Override
    @Transactional
    public ComplaintResponse createComplaint(CreateComplaintRequest request) {
        Long currentUserId = requireCurrentUserId();
        if (!authenticatedUserProvider.hasAnyRole(
                SecurityConstants.ROLE_CUSTOMER,
                SecurityConstants.ROLE_TECHNICIAN,
                SecurityConstants.ROLE_MANAGER,
                SecurityConstants.ROLE_ADMIN)) {
            throw new AccessDeniedException("A recognized role is required to create a complaint");
        }
        if (request == null) {
            throw new IllegalArgumentException("Create complaint request must not be null");
        }

        String normalizedTitle = normalizeRequiredText(
                request.getTitle(),
                "Complaint title",
                ComplaintConstants.MIN_TITLE_LENGTH,
                ComplaintConstants.MAX_TITLE_LENGTH
        );
        String normalizedDescription = normalizeRequiredText(
                request.getDescription(),
                "Complaint description",
                ComplaintConstants.MIN_DESCRIPTION_LENGTH,
                ComplaintConstants.MAX_DESCRIPTION_LENGTH
        );
        if (request.getCategory() == null) {
            throw new IllegalArgumentException("Complaint category is required");
        }

        ComplaintPriority priority = request.getPriority() != null
                ? request.getPriority()
                : ComplaintPriority.MEDIUM;
        String normalizedLocation = normalizeLocation(request.getLocation());
        String referenceNumber = selectAvailableReferenceNumber();

        Complaint complaint = Complaint.builder()
                .referenceNumber(referenceNumber)
                .reporterUserId(currentUserId)
                .title(normalizedTitle)
                .description(normalizedDescription)
                .category(request.getCategory())
                .priority(priority)
                .status(ComplaintStatus.OPEN)
                .location(normalizedLocation)
                .build();

        Complaint savedComplaint = complaintRepository.save(complaint);
        log.info("Created complaint {} with reference {} for user {}",
                savedComplaint.getComplaintId(), savedComplaint.getReferenceNumber(), currentUserId);
        return ComplaintResponse.fromEntity(savedComplaint);
    }

    @Override
    @Transactional(readOnly = true)
    public ComplaintResponse getComplaintById(Long complaintId) {
        Long currentUserId = requireCurrentUserId();
        validateComplaintId(complaintId);

        Complaint complaint = findActiveComplaintById(complaintId);
        enforceReadAccess(complaint, currentUserId);
        log.debug("Fetched complaint {} for user {}", complaintId, currentUserId);

        return ComplaintResponse.fromEntity(complaint);
    }

    @Override
    @Transactional(readOnly = true)
    public ComplaintResponse getComplaintByReferenceNumber(String referenceNumber) {
        Long currentUserId = requireCurrentUserId();
        if (referenceNumber == null || referenceNumber.isBlank()) {
            throw new IllegalArgumentException("Reference number must not be blank");
        }

        String normalizedReference = referenceNumber.trim().toUpperCase(Locale.ROOT);
        Complaint complaint = complaintRepository.findByReferenceNumberAndDeletedAtIsNull(normalizedReference)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint", "referenceNumber", normalizedReference));

        enforceReadAccess(complaint, currentUserId);
        log.debug("Fetched complaint by reference {} for user {}", normalizedReference, currentUserId);

        return ComplaintResponse.fromEntity(complaint);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ComplaintSummaryResponse> getComplaints(
            int page,
            int size,
            ComplaintStatus status,
            ComplaintCategory category,
            ComplaintPriority priority) {
        requireCurrentUserId();
        if (!authenticatedUserProvider.hasAnyRole(
                SecurityConstants.ROLE_TECHNICIAN,
                SecurityConstants.ROLE_MANAGER,
                SecurityConstants.ROLE_ADMIN)) {
            throw new AccessDeniedException("Only staff roles may list all complaints");
        }
        validatePagination(page, size);

        Pageable pageable = PageRequest.of(page, size, DEFAULT_COMPLAINT_SORT);
        Specification<Complaint> specification = buildFilterSpecification(status, category, priority);
        Page<Complaint> pageResult = complaintRepository.findAll(specification, pageable);
        log.debug("Listed {} complaints on page {} with size {}", pageResult.getTotalElements(), page, size);

        return toPageResponse(pageResult);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ComplaintSummaryResponse> getMyComplaints(int page, int size) {
        Long currentUserId = requireCurrentUserId();
        validatePagination(page, size);

        Pageable pageable = PageRequest.of(page, size, DEFAULT_COMPLAINT_SORT);
        Page<Complaint> pageResult = complaintRepository.findAllByReporterUserIdAndDeletedAtIsNull(
                currentUserId,
                pageable
        );
        log.debug("Listed {} complaints for user {} on page {}", pageResult.getTotalElements(), currentUserId, page);

        return toPageResponse(pageResult);
    }

    @Override
    @Transactional
    public ComplaintResponse updateComplaint(Long complaintId, UpdateComplaintRequest request) {
        Long currentUserId = requireCurrentUserId();
        validateComplaintId(complaintId);
        if (request == null) {
            throw new IllegalArgumentException("Update complaint request must not be null");
        }
        if (request.getTitle() == null
                && request.getDescription() == null
                && request.getCategory() == null
                && request.getPriority() == null
                && request.getLocation() == null) {
            throw new IllegalArgumentException(
                    "At least one field must be provided to update the complaint"
            );
        }

        Complaint complaint = findActiveComplaintById(complaintId);
        enforceUpdateAccess(complaint, currentUserId);

        String normalizedTitle = request.getTitle() != null
                ? normalizeRequiredText(
                        request.getTitle(),
                        "Complaint title",
                        ComplaintConstants.MIN_TITLE_LENGTH,
                        ComplaintConstants.MAX_TITLE_LENGTH
                )
                : null;
        String normalizedDescription = request.getDescription() != null
                ? normalizeRequiredText(
                        request.getDescription(),
                        "Complaint description",
                        ComplaintConstants.MIN_DESCRIPTION_LENGTH,
                        ComplaintConstants.MAX_DESCRIPTION_LENGTH
                )
                : null;
        boolean hasLocationUpdate = request.getLocation() != null;
        String normalizedLocation = hasLocationUpdate ? normalizeLocation(request.getLocation()) : null;

        if (normalizedTitle != null) {
            complaint.setTitle(normalizedTitle);
        }
        if (normalizedDescription != null) {
            complaint.setDescription(normalizedDescription);
        }
        if (request.getCategory() != null) {
            complaint.setCategory(request.getCategory());
        }
        if (request.getPriority() != null) {
            complaint.setPriority(request.getPriority());
        }
        if (hasLocationUpdate) {
            complaint.setLocation(normalizedLocation);
        }

        Complaint savedComplaint = complaintRepository.save(complaint);
        log.info("Updated complaint {} by user {}", savedComplaint.getComplaintId(), currentUserId);
        return ComplaintResponse.fromEntity(savedComplaint);
    }

    @Override
    @Transactional
    public ComplaintResponse updateComplaintStatus(Long complaintId, ComplaintStatus newStatus) {
        Long currentUserId = requireCurrentUserId();
        validateComplaintId(complaintId);
        if (newStatus == null) {
            throw new IllegalArgumentException("New complaint status must not be null");
        }

        boolean isManagerOrAdmin = authenticatedUserProvider.hasAnyRole(
                SecurityConstants.ROLE_MANAGER,
                SecurityConstants.ROLE_ADMIN);
        boolean isTechnician = authenticatedUserProvider.hasAnyRole(SecurityConstants.ROLE_TECHNICIAN);
        if (!isManagerOrAdmin && !isTechnician) {
            throw new AccessDeniedException("You do not have permission to update complaint status");
        }

        Complaint complaint = findActiveComplaintById(complaintId);
        ComplaintStatus currentStatus = complaint.getStatus();
        if (currentStatus == null) {
            throw new InvalidStatusTransitionException(
                    "Complaint " + complaintId + " has no current status and cannot transition to " + newStatus
            );
        }

        if (currentStatus == newStatus) {
            throw new InvalidStatusTransitionException("Complaint is already in status " + newStatus);
        }

        Set<ComplaintStatus> allowedNextStatuses = ALLOWED_TRANSITIONS.getOrDefault(
                currentStatus,
                EnumSet.noneOf(ComplaintStatus.class)
        );
        if (!allowedNextStatuses.contains(newStatus)) {
            throw new InvalidStatusTransitionException(currentStatus, newStatus);
        }

        if (!isManagerOrAdmin) {
            Set<ComplaintStatus> technicianAllowed = TECHNICIAN_ALLOWED_TRANSITIONS.getOrDefault(
                    currentStatus,
                    EnumSet.noneOf(ComplaintStatus.class)
            );
            if (!technicianAllowed.contains(newStatus)) {
                throw new AccessDeniedException(
                        "Technicians are not permitted to transition complaint status from "
                                + currentStatus + " to " + newStatus
                );
            }
        }

        complaint.setStatus(newStatus);
        Complaint savedComplaint = complaintRepository.save(complaint);
        log.info("Transitioned complaint {} status from {} to {} by user {}",
                savedComplaint.getComplaintId(), currentStatus, newStatus, currentUserId);
        return ComplaintResponse.fromEntity(savedComplaint);
    }

    @Override
    @Transactional
    public void deleteComplaint(Long complaintId) {
        Long currentUserId = requireCurrentUserId();
        validateComplaintId(complaintId);

        Complaint complaint = findActiveComplaintById(complaintId);
        enforceDeleteAccess(complaint, currentUserId);

        complaint.setDeletedAt(LocalDateTime.now());
        complaintRepository.save(complaint);
        log.info("Soft-deleted complaint {} by user {}", complaintId, currentUserId);
    }

    private Long requireCurrentUserId() {
        Long userId = authenticatedUserProvider.getCurrentUserId();
        if (userId == null) {
            throw new AuthenticationCredentialsNotFoundException("Authenticated user context is required");
        }
        return userId;
    }

    private Complaint findActiveComplaintById(Long complaintId) {
        return complaintRepository.findByComplaintIdAndDeletedAtIsNull(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint", "id", complaintId));
    }

    private void enforceReadAccess(Complaint complaint, Long currentUserId) {
        if (authenticatedUserProvider.hasAnyRole(
                SecurityConstants.ROLE_TECHNICIAN,
                SecurityConstants.ROLE_MANAGER,
                SecurityConstants.ROLE_ADMIN)) {
            return;
        }
        if (authenticatedUserProvider.hasAnyRole(SecurityConstants.ROLE_CUSTOMER)
                && Objects.equals(complaint.getReporterUserId(), currentUserId)) {
            return;
        }
        throw new AccessDeniedException("You do not have permission to view this complaint");
    }

    private void enforceUpdateAccess(Complaint complaint, Long currentUserId) {
        if (authenticatedUserProvider.hasAnyRole(
                SecurityConstants.ROLE_MANAGER,
                SecurityConstants.ROLE_ADMIN)) {
            return;
        }
        if (authenticatedUserProvider.hasAnyRole(SecurityConstants.ROLE_CUSTOMER)) {
            if (!Objects.equals(complaint.getReporterUserId(), currentUserId)) {
                throw new AccessDeniedException("Customers can only update their own complaints");
            }
            if (complaint.getStatus() != ComplaintStatus.OPEN) {
                throw new AccessDeniedException("Customers can only update complaints while status is OPEN");
            }
            return;
        }
        throw new AccessDeniedException("You do not have permission to update this complaint");
    }

    private void enforceDeleteAccess(Complaint complaint, Long currentUserId) {
        if (authenticatedUserProvider.hasAnyRole(SecurityConstants.ROLE_ADMIN)) {
            return;
        }
        if (authenticatedUserProvider.hasAnyRole(SecurityConstants.ROLE_MANAGER)) {
            if (complaint.getStatus() != ComplaintStatus.OPEN) {
                throw new AccessDeniedException("Managers can only delete complaints while status is OPEN");
            }
            return;
        }
        if (authenticatedUserProvider.hasAnyRole(SecurityConstants.ROLE_CUSTOMER)) {
            if (!Objects.equals(complaint.getReporterUserId(), currentUserId)) {
                throw new AccessDeniedException("Customers can only delete their own complaints");
            }
            if (complaint.getStatus() != ComplaintStatus.OPEN) {
                throw new AccessDeniedException("Customers can only delete complaints while status is OPEN");
            }
            return;
        }
        throw new AccessDeniedException("You do not have permission to delete this complaint");
    }

    private Specification<Complaint> buildFilterSpecification(
            ComplaintStatus status,
            ComplaintCategory category,
            ComplaintPriority priority) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.isNull(root.get(ComplaintConstants.DELETED_AT_FIELD)));

            if (status != null) {
                predicates.add(criteriaBuilder.equal(root.get(ComplaintConstants.STATUS_FIELD), status));
            }
            if (category != null) {
                predicates.add(criteriaBuilder.equal(root.get(ComplaintConstants.CATEGORY_FIELD), category));
            }
            if (priority != null) {
                predicates.add(criteriaBuilder.equal(root.get(ComplaintConstants.PRIORITY_FIELD), priority));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private PageResponse<ComplaintSummaryResponse> toPageResponse(Page<Complaint> pageResult) {
        List<ComplaintSummaryResponse> content = pageResult.getContent().stream()
                .map(ComplaintSummaryResponse::fromEntity)
                .toList();

        return PageResponse.<ComplaintSummaryResponse>builder()
                .content(content)
                .page(pageResult.getNumber())
                .size(pageResult.getSize())
                .totalElements(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .last(pageResult.isLast())
                .build();
    }

    private String selectAvailableReferenceNumber() {
        for (int attempt = 1; attempt <= ComplaintConstants.MAX_REFERENCE_NUMBER_ATTEMPTS; attempt++) {
            String candidateReference = generateReferenceNumber();
            // Pre-check avoids obvious collisions; DB unique constraint remains the authoritative guard.
            if (!complaintRepository.existsByReferenceNumber(candidateReference)) {
                return candidateReference;
            }
            log.debug("Reference number {} already exists during pre-check (attempt {}/{})",
                    candidateReference, attempt, ComplaintConstants.MAX_REFERENCE_NUMBER_ATTEMPTS);
        }

        throw new IllegalStateException(
                "Unable to generate a unique complaint reference number after "
                        + ComplaintConstants.MAX_REFERENCE_NUMBER_ATTEMPTS + " attempts"
        );
    }

    private String generateReferenceNumber() {
        int year = Year.now().getValue();
        int randomSuffix = SECURE_RANDOM.nextInt(ComplaintConstants.REFERENCE_NUMBER_BOUND);
        return String.format(Locale.ROOT, ComplaintConstants.REFERENCE_NUMBER_FORMAT, year, randomSuffix);
    }

    private void validateComplaintId(Long complaintId) {
        if (complaintId == null || complaintId <= 0) {
            throw new IllegalArgumentException("Complaint ID must be a positive number");
        }
    }

    private void validatePagination(int page, int size) {
        if (page < 0) {
            throw new IllegalArgumentException("Page index must be non-negative");
        }
        if (size < 1 || size > ComplaintConstants.MAX_PAGE_SIZE) {
            throw new IllegalArgumentException(
                    "Size must be between 1 and " + ComplaintConstants.MAX_PAGE_SIZE);
        }
    }

    private String normalizeRequiredText(String value, String fieldLabel, int minLength, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldLabel + " must not be blank");
        }
        String trimmed = value.trim();
        if (trimmed.length() < minLength || trimmed.length() > maxLength) {
            throw new IllegalArgumentException(
                    fieldLabel + " must be between " + minLength + " and " + maxLength + " characters"
            );
        }
        return trimmed;
    }

    private String normalizeLocation(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() > ComplaintConstants.MAX_LOCATION_LENGTH) {
            throw new IllegalArgumentException(
                    "Complaint location must not exceed "
                            + ComplaintConstants.MAX_LOCATION_LENGTH + " characters"
            );
        }
        return trimmed;
    }
}
