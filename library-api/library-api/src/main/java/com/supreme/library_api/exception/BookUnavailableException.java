package com.supreme.library_api.exception;

public class BookUnavailableException
        extends RuntimeException {

    public BookUnavailableException(String message) {
        super(message);
    }
}