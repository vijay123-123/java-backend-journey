package com.supreme.employee_api.model;

import jakarta.validation.constraints.*;

public record EmployeeRequest(

        // TODO: Name validation
        @NotBlank
        @NotNull
        @NotEmpty
        String name,

        // TODO: Email validation
        @Email
        @NotNull
        String email,

        // TODO: Department validation
        @NotNull
        Department department,

        // TODO: Salary validation
        @NotNull
        @Min(15000)
        Integer salary

) {}