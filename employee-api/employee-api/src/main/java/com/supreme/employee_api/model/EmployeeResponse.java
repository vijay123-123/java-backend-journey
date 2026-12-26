package com.supreme.employee_api.model;

public record EmployeeResponse(
        int id,
        String name,
        String email,
        Department department
) {}