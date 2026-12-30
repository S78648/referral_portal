package com.portal.referralportal.exception;

import com.portal.referralportal.util.MessageConstants;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException() {
        super(MessageConstants.RESOURCE_NOT_FOUND);
    }

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public ResourceNotFoundException(Throwable cause) {
        super(MessageConstants.RESOURCE_NOT_FOUND, cause);
    }
}
