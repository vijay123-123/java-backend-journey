package com.supreme.library_api.models;

public record BookRequest(
        String title,
        String author,
        int totalCopies
) {}