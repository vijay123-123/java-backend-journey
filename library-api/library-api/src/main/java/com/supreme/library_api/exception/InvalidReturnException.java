package com.supreme.library_api.exception;

public class InvalidReturnException
        extends RuntimeException {

    public InvalidReturnException(String message) {
        super(message);
    }
}