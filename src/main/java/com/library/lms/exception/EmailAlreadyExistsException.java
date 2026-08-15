package com.library.lms.exception;

// Thrown when a registration attempt uses an email address that's
// already associated with an existing member account.
public class EmailAlreadyExistsException extends RuntimeException {

    public EmailAlreadyExistsException(String message) {
        super(message);
    }
}
