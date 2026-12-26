package com.supreme.employee_api.controller;

import java.net.http.HttpResponse;
import java.util.List;

import com.supreme.employee_api.model.Department;
import com.supreme.employee_api.model.Employee;
import com.supreme.employee_api.model.EmployeeRequest;
import com.supreme.employee_api.model.EmployeeResponse;
import com.supreme.employee_api.service.EmployeeService;
import jakarta.validation.Valid;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    // TODO: Implement POST /employees
    // TODO: Implement GET /employees
    // TODO: Implement GET /employees/{id}
    // TODO: Implement PUT /employees/{id}
    // TODO: Implement DELETE /employees/{id}

    @GetMapping
    List<EmployeeResponse> getEmployees(@RequestParam(required = false) Department department){
        return service.getAllEmployees(department);
    }

    @GetMapping("/{id}")
    EmployeeResponse getEmployee(@PathVariable int id) {
        return service.getEmployee(id);
    }

    @PostMapping
    ResponseEntity<EmployeeResponse> registerEmployee(@RequestBody @Valid EmployeeRequest e) {
        return ResponseEntity.status(201).body(service.register(e));
    }

    @PutMapping("/{id}")
    EmployeeResponse updateEmployee(@PathVariable int id , @RequestBody @Valid EmployeeRequest e) {
        return service.update(id,e);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void DeleteEmployee(@PathVariable int id) {
        service.delete(id);
    }
}