package com.supreme.employee_api.model;

import java.util.Map;

public record ValidationErrorResponse(
        String message,
        Map<String, String> errors
) {}