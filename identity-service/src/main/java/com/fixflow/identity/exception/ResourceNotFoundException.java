package com.fixflow.identity.exception;

import com.fixflow.identity.constant.ErrorConstants;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format(ErrorConstants.RESOURCE_NOT_FOUND_FORMAT, resourceName, fieldName, fieldValue));
    }
}
