package com.deloitte.projectservice.exception;

public class InvalidProjectDataException extends RuntimeException {

    public InvalidProjectDataException(String message) {
        super(message);
    }

    public InvalidProjectDataException(String field, String reason) {
        super("Invalid project data - " + field + ": " + reason);
    }
}
