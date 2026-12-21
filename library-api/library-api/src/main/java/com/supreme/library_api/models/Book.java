package com.supreme.library_api.models;

public record Book(
        int id,
        String title,
        String author,
        int totalCopies,
        int availableCopies
) {}
