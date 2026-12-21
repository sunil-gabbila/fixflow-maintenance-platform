package com.fixflow.complaint.controller;

import com.fixflow.complaint.constant.ApiConstants;
import com.fixflow.complaint.constant.ComplaintConstants;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fixflow.complaint.dto.request.CreateComplaintRequest;
import com.fixflow.complaint.dto.request.UpdateComplaintRequest;
import com.fixflow.complaint.dto.request.UpdateComplaintStatusRequest;
import com.fixflow.complaint.dto.response.ApiResponse;
import com.fixflow.complaint.dto.response.ComplaintResponse;
import com.fixflow.complaint.dto.response.ComplaintSummaryResponse;
import com.fixflow.complaint.dto.response.PageResponse;
import com.fixflow.complaint.enums.ComplaintCategory;
import com.fixflow.complaint.enums.ComplaintPriority;
import com.fixflow.complaint.enums.ComplaintStatus;
import com.fixflow.complaint.service.ComplaintService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * REST controller exposing complaint lifecycle and query endpoints under
 * {@code /api/v1/complaints}.
 */
@RestController
@RequestMapping("/api/v1/complaints")
@RequiredArgsConstructor
public class ComplaintController {

        private final ComplaintService complaintService;

        @PostMapping({ "", "/" })
        public ResponseEntity<ApiResponse<ComplaintResponse>> createComplaint(
                        @Valid @RequestBody CreateComplaintRequest request) {
                ComplaintResponse complaintResponse = complaintService.createComplaint(request);
                return ResponseEntity.status(HttpStatus.CREATED)
                                .body(ApiResponse.success(ApiConstants.COMPLAINT_CREATED_MESSAGE, complaintResponse));
        }

        @GetMapping("/my")
        public ResponseEntity<ApiResponse<PageResponse<ComplaintSummaryResponse>>> getMyComplaints(
                        @RequestParam(value = "page", defaultValue = "" + ComplaintConstants.DEFAULT_PAGE) int page,
                        @RequestParam(value = "size", defaultValue = "" + ComplaintConstants.DEFAULT_PAGE_SIZE) int size) {
                PageResponse<ComplaintSummaryResponse> pageResponse = complaintService.getMyComplaints(page, size);
                return ResponseEntity.ok(ApiResponse.success(ApiConstants.MY_COMPLAINTS_FETCHED_MESSAGE, pageResponse));
        }

        @GetMapping("/reference/{referenceNumber}")
        public ResponseEntity<ApiResponse<ComplaintResponse>> getComplaintByReferenceNumber(
                        @PathVariable("referenceNumber") String referenceNumber) {
                ComplaintResponse complaintResponse = complaintService.getComplaintByReferenceNumber(referenceNumber);
                return ResponseEntity.ok(ApiResponse.success(ApiConstants.COMPLAINT_FETCHED_MESSAGE, complaintResponse));
        }

        @GetMapping("/{id}")
        public ResponseEntity<ApiResponse<ComplaintResponse>> getComplaintById(
                        @PathVariable("id") Long id) {
                ComplaintResponse complaintResponse = complaintService.getComplaintById(id);
                return ResponseEntity.ok(ApiResponse.success(ApiConstants.COMPLAINT_FETCHED_MESSAGE, complaintResponse));
        }

        @GetMapping({ "", "/" })
        public ResponseEntity<ApiResponse<PageResponse<ComplaintSummaryResponse>>> getComplaints(
                        @RequestParam(value = "page", defaultValue = "" + ComplaintConstants.DEFAULT_PAGE) int page,
                        @RequestParam(value = "size", defaultValue = "" + ComplaintConstants.DEFAULT_PAGE_SIZE) int size,
                        @RequestParam(value = "status", required = false) ComplaintStatus status,
                        @RequestParam(value = "category", required = false) ComplaintCategory category,
                        @RequestParam(value = "priority", required = false) ComplaintPriority priority) {
                PageResponse<ComplaintSummaryResponse> pageResponse = complaintService.getComplaints(page, size, status,
                                category, priority);
                return ResponseEntity.ok(ApiResponse.success(ApiConstants.COMPLAINTS_FETCHED_MESSAGE, pageResponse));
        }

        @PatchMapping("/{id}")
        public ResponseEntity<ApiResponse<ComplaintResponse>> updateComplaint(
                        @PathVariable("id") Long id,
                        @Valid @RequestBody UpdateComplaintRequest request) {
                ComplaintResponse complaintResponse = complaintService.updateComplaint(id, request);
                return ResponseEntity.ok(ApiResponse.success(ApiConstants.COMPLAINT_UPDATED_MESSAGE, complaintResponse));
        }

        @PatchMapping("/{id}/status")
        public ResponseEntity<ApiResponse<ComplaintResponse>> updateComplaintStatus(
                        @PathVariable("id") Long id,
                        @Valid @RequestBody UpdateComplaintStatusRequest request) {
                ComplaintResponse complaintResponse = complaintService.updateComplaintStatus(id, request.getStatus());
                return ResponseEntity
                                .ok(ApiResponse.success(ApiConstants.COMPLAINT_STATUS_UPDATED_MESSAGE, complaintResponse));
        }

        @DeleteMapping("/{id}")
        public ResponseEntity<ApiResponse<Void>> deleteComplaint(
                        @PathVariable("id") Long id) {
                complaintService.deleteComplaint(id);
                return ResponseEntity.ok(ApiResponse.success(ApiConstants.COMPLAINT_DELETED_MESSAGE, null));
        }
}
