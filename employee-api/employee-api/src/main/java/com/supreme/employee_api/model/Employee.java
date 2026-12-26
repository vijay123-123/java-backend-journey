package com.supreme.employee_api.model;

public record Employee(
        int id,
        String name,
        String email,
        Department department,
        int salary
) {}