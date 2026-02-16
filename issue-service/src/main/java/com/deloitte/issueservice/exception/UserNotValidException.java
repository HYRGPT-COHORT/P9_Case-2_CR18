package com.deloitte.issueservice.exception;

public class UserNotValidException extends RuntimeException {

    public UserNotValidException(String message) {
        super(message);
    }

    public UserNotValidException(Long userId) {
        super("User with ID " + userId + " is not valid or does not exist.");
    }

}
