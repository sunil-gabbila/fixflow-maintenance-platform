package com.fixflow.complaint.exception;

import com.fixflow.complaint.enums.ComplaintStatus;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when a complaint status transition violates the allowed workflow rules.
 * Intended HTTP mapping: 409 Conflict.
 */
@ResponseStatus(HttpStatus.CONFLICT)
public class InvalidStatusTransitionException extends RuntimeException {

    public InvalidStatusTransitionException(String message) {
        super(message);
    }

    public InvalidStatusTransitionException(ComplaintStatus currentStatus, ComplaintStatus targetStatus) {
        super(String.format("Invalid complaint status transition from %s to %s", currentStatus, targetStatus));
    }
}
