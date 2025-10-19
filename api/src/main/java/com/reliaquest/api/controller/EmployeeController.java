package com.reliaquest.api.controller;

import com.reliaquest.api.model.CreateEmployee;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.service.EmployeeService;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;

@Slf4j
@RestController
public class EmployeeController implements IEmployeeController {

    private final EmployeeService employeeService;

    private final String RateLimitLog = "Rate limit exceeded after retries.";

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @Override
    @GetMapping()
    public ResponseEntity<List<Employee>> getAllEmployees() {
        try {
            List<Employee> employees = employeeService.getAllEmployees();
            if (employees == null || employees.isEmpty()) {
                log.warn("No employees found.");
                return ResponseEntity.noContent().build();
            }
            return ResponseEntity.ok(employees);
        } catch (HttpClientErrorException.TooManyRequests e) {
            log.error(RateLimitLog, e);
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        } catch (Exception e) {
            log.error("Failed to fetch employees", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Override
    public ResponseEntity<List> getEmployeesByNameSearch(String searchString) {
        try {
            List<Employee> employees = employeeService.getEmployeeByNameSearch(searchString);
            if (employees == null || employees.isEmpty()) {
                log.warn("No employees found with this name.");
                return ResponseEntity.noContent().build();
            }
            return ResponseEntity.ok(employees);
        } catch (HttpClientErrorException.TooManyRequests e) {
            log.error(RateLimitLog, e);
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        } catch (Exception e) {
            log.error("Failed to fetch employee by id: {}", searchString, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Override
    public ResponseEntity getEmployeeById(String id) {
        try {
            Employee employee = employeeService.getEmployeeById(id);
            if (employee == null) {
                log.warn("Employee not found by id: {}", id);
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(employee);
        } catch (HttpClientErrorException.NotFound e) {
            log.warn("Employee not found by id: {}", id);
            return ResponseEntity.notFound().build();
        } catch (HttpClientErrorException.TooManyRequests e) {
            log.error(RateLimitLog, e);
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        } catch (Exception e) {
            log.error("Failed to fetch employee by id: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Override
    public ResponseEntity<Integer> getHighestSalaryOfEmployees() {
        try {
            Integer highestSalary = employeeService.getHighestSalary();
            if (highestSalary == null) {
                return ResponseEntity.noContent().build();
            }
            return ResponseEntity.ok(highestSalary);
        } catch (HttpClientErrorException.TooManyRequests e) {
            log.error(RateLimitLog, e);
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        } catch (Exception e) {
            log.error("Failed to fetch highest salary", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Override
    public ResponseEntity<List<String>> getTopTenHighestEarningEmployeeNames() {
        try {
            List<String> topTenEmployeeNames = employeeService.getTopTenHighestEarningEmployeeNames();
            if (topTenEmployeeNames == null || topTenEmployeeNames.isEmpty()) {
                return ResponseEntity.noContent().build();
            }
            return ResponseEntity.ok(topTenEmployeeNames);
        } catch (HttpClientErrorException.TooManyRequests e) {
            log.error(RateLimitLog, e);
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        } catch (Exception e) {
            log.error("Failed to fetch top ten highest earning employee names", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Override
    public ResponseEntity createEmployee(Object employeeInput) {
        try {
            if (!(employeeInput instanceof CreateEmployee)) {
                log.error("Invalid employee data. Employee: {}", employeeInput);
                return ResponseEntity.badRequest().build();
            }
            Employee employee = employeeService.create((CreateEmployee) employeeInput);
            if (employee == null) {
                return ResponseEntity.badRequest().build();
            }
            return ResponseEntity.ok(employee);
        } catch (HttpClientErrorException.TooManyRequests e) {
            log.error(RateLimitLog, e);
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        } catch (Exception e) {
            log.error("Failed to create employee", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Override
    public ResponseEntity<String> deleteEmployeeById(String id) {
        try {
            boolean deleted = employeeService.delete(id);
            if (deleted) {
                return ResponseEntity.ok("Employee deleted successfully.");
            }
            return ResponseEntity.notFound().build();
        } catch (HttpClientErrorException.TooManyRequests e) {
            log.error(RateLimitLog, e);
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        } catch (Exception e) {
            log.error("Failed to delete employee by id: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
