package com.fixflow.complaint.repository;

import com.fixflow.complaint.entity.Complaint;
import com.fixflow.complaint.enums.ComplaintCategory;
import com.fixflow.complaint.enums.ComplaintPriority;
import com.fixflow.complaint.enums.ComplaintStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long>, JpaSpecificationExecutor<Complaint> {

    Optional<Complaint> findByComplaintIdAndDeletedAtIsNull(Long complaintId);

    Optional<Complaint> findByReferenceNumberAndDeletedAtIsNull(String referenceNumber);

    boolean existsByReferenceNumber(String referenceNumber);

    Page<Complaint> findAllByDeletedAtIsNull(Pageable pageable);

    Page<Complaint> findAllByReporterUserIdAndDeletedAtIsNull(Long reporterUserId, Pageable pageable);

    Page<Complaint> findAllByStatusAndDeletedAtIsNull(ComplaintStatus status, Pageable pageable);

    Page<Complaint> findAllByCategoryAndDeletedAtIsNull(ComplaintCategory category, Pageable pageable);

    Page<Complaint> findAllByPriorityAndDeletedAtIsNull(ComplaintPriority priority, Pageable pageable);
}
