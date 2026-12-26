package com.supreme.employee_api.service;

import java.util.*;

import com.supreme.employee_api.exception.DuplicateEmailException;
import com.supreme.employee_api.exception.EmployeeNotFoundException;
import com.supreme.employee_api.model.Department;
import com.supreme.employee_api.model.Employee;
import com.supreme.employee_api.model.EmployeeRequest;
import com.supreme.employee_api.model.EmployeeResponse;
import com.supreme.employee_api.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import javax.swing.text.html.Option;

@Service
public class EmployeeService {

    private final EmployeeRepository repository;

    public EmployeeService(EmployeeRepository repository) {
        this.repository = repository;
    }

    public EmployeeResponse register(
            EmployeeRequest request) {

        // TODO: Normalize email
        // TODO: Check duplicate email
        // TODO: Create employee with ID 0
        // TODO: Save employee
        // TODO: Return response DTO
        //validateEmployeeRequest(request);
        String email = request.email().toLowerCase(Locale.ROOT);
        checkDuplicateEmail(email,0);
        return toDTO(repository.save(
                new Employee(0,request.name(),email,request.department(),request.salary())
        ));
    }

    private void checkDuplicateEmail(String email,int id) {
        Optional<Employee> emp = repository.findByEmail(email);
        if(emp.isPresent() && emp.get().id()!=id) {
            throw new DuplicateEmailException("email already exit");
        }
    }
//    private void checkDuplicateEmail(String email,int id) {
//        if(repository.findAll().stream().
//                anyMatch(e->email.equalsIgnoreCase(e.email()) && e.id()!=id)) {
//            throw new DuplicateEmailException("email already exist");
//        }
//    }

//    private void validateEmployeeRequest(EmployeeRequest request) {
//        if(request==null || request.name()==null || request.name().isBlank() ||
//        request.email()==null || request.email().isBlank() || request.department()==null ||
//                request.salary()==null || request.salary()<15000) {
//            throw new IllegalArgumentException("invalid arguments");
//        }
//        checkEmail(request.email());
//        boolean flag = Arrays.stream(Department.values()).anyMatch(d -> d.equals(request.department()));
//        if(!flag) throw new IllegalArgumentException("invalid department");
//    }
//    private void checkEmail(String email) {
//        if(!email.matches("[^@\\s]+@[^@\\s]+")) {
//            throw new IllegalArgumentException("email format is wrong");
//        }
//    }

    public EmployeeResponse getEmployee(int id) {

        // TODO: Find employee
        // TODO: Return DTO
        return toDTO(findEmployee(id));
    }


    public List<EmployeeResponse> getAllEmployees(
            Department department) {

        // TODO: Optional department filtering
        // TODO: Sort by ID
        // TODO: Convert to response DTOs

        return repository.findAll().stream().
                filter(e -> (department==null)||(e.department().equals(department))).
                sorted((a,b)->Integer.compare(a.id(),b.id())).
                map(e -> toDTO(e)).
                toList();
    }

    public EmployeeResponse update(
            int id, EmployeeRequest request) {

        // TODO: Find existing employee
        // TODO: Normalize email
        // TODO: Check duplicate email
        // TODO: Save replacement employee
        // TODO: Return response DTO
        //validateEmployeeRequest(request);
        String email = request.email().toLowerCase(Locale.ROOT);
        Employee e = findEmployee(id);
        checkDuplicateEmail(email,id);
        return toDTO(
            repository.save(new Employee(id,request.name(),email,
                    request.department(),request.salary()))
        );
    }

    public void delete(int id) {

        // TODO: Ensure employee exists
        // TODO: Delete employee
        findEmployee(id);
        repository.deleteById(id);
    }

    private Employee findEmployee(int id) {

        // TODO: Use repository.findById()
        // TODO: Throw EmployeeNotFoundException
        if(id<=0) throw new IllegalArgumentException("invalid id");
        return repository.findById(id).orElseThrow(
                ()->new EmployeeNotFoundException("employee not found")
        );
    }

    private EmployeeResponse toDTO(Employee employee) {

        return new EmployeeResponse(
                employee.id(),employee.name(),employee.email(),employee.department()
        );
    }
}