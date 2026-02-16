package com.deloitte.issueservice.exception;

public class InvalidIssueDataException extends RuntimeException {

    public InvalidIssueDataException(String message) {
        super(message);
    }

    public InvalidIssueDataException(String field, String reason) {
        super("Invalid issue data - " + field + ": " + reason);
    }
}
