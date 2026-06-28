package com.example.meetingroom.employee.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record EmployeeRequest(
        @NotBlank String employeeCode,
        @NotBlank String name,
        @Email @NotBlank String email,
        String department
) {
}
