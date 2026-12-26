package com.supreme.employee_api.repository;

import java.util.*;

import com.supreme.employee_api.model.Department;
import com.supreme.employee_api.model.Employee;
import org.springframework.stereotype.Repository;

@Repository
public class EmployeeRepository {

    private final Map<Integer, Employee> employees =
            new HashMap<>();

    private int nextId = 3;

    public EmployeeRepository() {

        employees.put(1, new Employee(
                1, "Vijay", "vijay@gmail.com",
                Department.IT, 30000
        ));

        employees.put(2, new Employee(
                2, "Rahul", "rahul@gmail.com",
                Department.HR, 25000
        ));
    }

    public List<Employee> findAll() {
        return new ArrayList<>(employees.values());
    }

    public Optional<Employee> findById(int id) {
        return Optional.ofNullable(employees.get(id));
    }

    public Optional<Employee> findByEmail(String email) {

        return employees.values().stream()
                .filter(e -> e.email().equalsIgnoreCase(email))
                .findFirst();
    }

    public Employee save(Employee employee) {

        if (employee.id() == 0) {

            employee = new Employee(
                    nextId++,
                    employee.name(),
                    employee.email(),
                    employee.department(),
                    employee.salary()
            );
        }

        employees.put(employee.id(), employee);

        return employee;
    }

    public void deleteById(int id) {
        employees.remove(id);
    }
}