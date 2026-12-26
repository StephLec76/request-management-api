package com.acme.requestmanagement.request.exception;

public class InvalidStatusTransitionException extends IllegalStateException {

    public InvalidStatusTransitionException(String message) {
        super(message);
    }

}
