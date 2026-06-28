package com.example.meetingroom.employee.controller;

import com.example.meetingroom.common.dto.ApiResponse;
import com.example.meetingroom.employee.dto.EmployeeRequest;
import com.example.meetingroom.employee.entity.Employee;
import com.example.meetingroom.employee.service.EmployeeService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {
    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public ApiResponse<List<Employee>> getEmployees() {
        return ApiResponse.success("Employees loaded", employeeService.findAll());
    }

    @GetMapping("/{employeeCode}")
    public ApiResponse<Employee> getEmployee(@PathVariable String employeeCode) {
        return ApiResponse.success("Employee loaded", employeeService.findByCode(employeeCode));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Employee> createEmployee(@Valid @RequestBody EmployeeRequest request) {
        return ApiResponse.success("Employee created", employeeService.create(request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteEmployee(@PathVariable Long id) {
        employeeService.delete(id);
        return ApiResponse.success("Employee deleted", null);
    }
}
