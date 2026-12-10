package com.fixflow.complaint.service;

import com.fixflow.complaint.dto.request.CreateComplaintRequest;
import com.fixflow.complaint.dto.request.UpdateComplaintRequest;
import com.fixflow.complaint.dto.response.ComplaintResponse;
import com.fixflow.complaint.dto.response.ComplaintSummaryResponse;
import com.fixflow.complaint.dto.response.PageResponse;
import com.fixflow.complaint.enums.ComplaintCategory;
import com.fixflow.complaint.enums.ComplaintPriority;
import com.fixflow.complaint.enums.ComplaintStatus;

/**
 * Service interface defining complaint lifecycle, retrieval, filtering, and status transition operations.
 */
public interface ComplaintService {

    ComplaintResponse createComplaint(CreateComplaintRequest request);

    ComplaintResponse getComplaintById(Long complaintId);

    ComplaintResponse getComplaintByReferenceNumber(String referenceNumber);

    PageResponse<ComplaintSummaryResponse> getComplaints(
            int page,
            int size,
            ComplaintStatus status,
            ComplaintCategory category,
            ComplaintPriority priority
    );

    PageResponse<ComplaintSummaryResponse> getMyComplaints(int page, int size);

    ComplaintResponse updateComplaint(Long complaintId, UpdateComplaintRequest request);

    ComplaintResponse updateComplaintStatus(Long complaintId, ComplaintStatus newStatus);

    void deleteComplaint(Long complaintId);
}
