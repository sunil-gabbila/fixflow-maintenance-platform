package com.fixflow.complaint.dto.response;

import com.fixflow.complaint.entity.Complaint;
import com.fixflow.complaint.enums.ComplaintCategory;
import com.fixflow.complaint.enums.ComplaintPriority;
import com.fixflow.complaint.enums.ComplaintStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ComplaintSummaryResponse {

    private Long complaintId;
    private String referenceNumber;
    private Long reporterUserId;
    private String title;
    private ComplaintCategory category;
    private ComplaintPriority priority;
    private ComplaintStatus status;
    private String location;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static ComplaintSummaryResponse fromEntity(Complaint complaint) {
        if (complaint == null) {
            return null;
        }

        return ComplaintSummaryResponse.builder()
                .complaintId(complaint.getComplaintId())
                .referenceNumber(complaint.getReferenceNumber())
                .reporterUserId(complaint.getReporterUserId())
                .title(complaint.getTitle())
                .category(complaint.getCategory())
                .priority(complaint.getPriority())
                .status(complaint.getStatus())
                .location(complaint.getLocation())
                .createdAt(complaint.getCreatedAt())
                .updatedAt(complaint.getUpdatedAt())
                .build();
    }
}
