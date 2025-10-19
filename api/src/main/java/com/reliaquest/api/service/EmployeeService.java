package com.reliaquest.api.service;

import com.reliaquest.api.model.CreateEmployee;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.Response;

import java.util.*;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Slf4j
@Service
public class EmployeeService {

    private final RestClient restClient;

    public EmployeeService() {
        this.restClient =
                RestClient.builder().baseUrl("http://localhost:8112/api/v1/").build();
    }

    @Retryable(
            retryFor = HttpClientErrorException.TooManyRequests.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 60000, multiplier = 1.5, maxDelay = 120000))
    public List<Employee> getAllEmployees() {

        ResponseEntity<Response<List<Employee>>> response =
                restClient.get().uri("/employee").retrieve().toEntity(new ParameterizedTypeReference<>() {});

        List<Employee> employees =
                response.getBody() != null ? response.getBody().getData() : new ArrayList<>();

        log.info("Successfully fetched all employees. Employee count: {}", employees.size());
        return employees;
    }

    @Retryable(
            retryFor = HttpClientErrorException.TooManyRequests.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 60000, multiplier = 1.5, maxDelay = 120000))
    public Employee getEmployeeById(String id) {

        ResponseEntity<Response<Employee>> response =
                restClient.get().uri("/employee/{id}", UUID.fromString(id)).retrieve().toEntity(new ParameterizedTypeReference<>() {});

        Employee employee = response.getBody() != null ? response.getBody().getData() : null;

        log.info("Successfully fetched employee by id: {}. Employee: {}", id, employee);
        return employee;
    }

    @Retryable(
            retryFor = HttpClientErrorException.TooManyRequests.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 60000, multiplier = 1.5, maxDelay = 120000))
    public List<Employee> getEmployeeByNameSearch(String searchString) {
        ResponseEntity<Response<List<Employee>>> response =
                restClient.get().uri("/employee").retrieve().toEntity(new ParameterizedTypeReference<>() {});

        List<Employee> employees =
                response.getBody() != null ? response.getBody().getData() : new ArrayList<>();

        employees.removeIf(employee -> !employee.getName().toLowerCase().contains(searchString.toLowerCase()));

        log.info(
                "Successfully fetched employees by name search: {}. Employee count: {}",
                searchString,
                employees.size());
        return employees;
    }

    @Retryable(
            retryFor = HttpClientErrorException.TooManyRequests.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 60000, multiplier = 1.5, maxDelay = 120000))
    public Integer getHighestSalary() {
        ResponseEntity<Response<List<Employee>>> response =
                restClient.get().uri("/employee").retrieve().toEntity(new ParameterizedTypeReference<>() {});

        List<Employee> employees =
                response.getBody() != null ? response.getBody().getData() : null;

        if (employees == null || employees.isEmpty()) {
            return null;
        }
        Integer highestSalary = employees.stream()
                .max(Comparator.comparing(Employee::getSalary))
                .map(Employee::getSalary)
                .orElse(null);

        if (highestSalary == null) {
            log.info("No employees salaries found.");
            return null;
        }

        log.info("Successfully fetched highest salary. Highest salary: {}", highestSalary);
        return highestSalary;
    }

    @Retryable(
            retryFor = HttpClientErrorException.TooManyRequests.class,
            maxAttempts = 5,
            backoff = @Backoff(delay = 60000, multiplier = 1.5, maxDelay = 120000))
    public List<String> getTopTenHighestEarningEmployeeNames() {
        ResponseEntity<Response<List<Employee>>> response =
                restClient.get().uri("/employee").retrieve().toEntity(new ParameterizedTypeReference<>() {});

        List<Employee> employees =
                response.getBody() != null ? response.getBody().getData() : null;
        if (employees == null || employees.isEmpty()) {
            return new ArrayList<>();
        }

        List<String> topTenEmployeeNames = employees.stream()
                .sorted(Comparator.comparing(Employee::getSalary).reversed())
                .limit(10)
                .map(Employee::getName)
                .toList();

        log.info(
                "Successfully fetched top ten highest earning employee names. Employee count: {}",
                topTenEmployeeNames.size());
        return topTenEmployeeNames;
    }

    @Retryable(
            retryFor = HttpClientErrorException.TooManyRequests.class,
            maxAttempts = 5,
            backoff = @Backoff(delay = 60000, multiplier = 1.5, maxDelay = 120000))
    public Employee create(CreateEmployee employee) {

        // Sanity check before sending to the server.
        if (employee == null
                || employee.getName().isBlank()
                || employee.getSalary() == null
                || employee.getSalary() <= 0
                || employee.getAge() == null
                || (employee.getAge() > 75 || employee.getAge() < 16)
                || employee.getTitle() == null
                || employee.getTitle().isBlank()) {
            log.warn("Invalid employee data. Employee: {}", employee);
            return null;
        }
        ResponseEntity<Response<Employee>> response = restClient
                .post()
                .uri("/employee")
                .header("Content-Type", "application/json")
                .body(employee)
                .retrieve()
                .toEntity(new ParameterizedTypeReference<>() {});

        Employee createdEmployee =
                response.getBody() != null ? response.getBody().getData() : null;

        log.info("Successfully created employee. Employee: {}", createdEmployee);
        return createdEmployee;
    }

    @Retryable(
            retryFor = HttpClientErrorException.TooManyRequests.class,
            maxAttempts = 5,
            backoff = @Backoff(delay = 60000, multiplier = 1.5, maxDelay = 120000))
    public boolean delete(String id) {
        Map<String, String> requestBody = Map.of("name", id);
        if (id.isBlank()) {
            return false;
        }
        ResponseEntity<Response<Boolean>> response =  restClient
                .method(HttpMethod.DELETE)
                .uri("/employee", id)
                .header("Content-Type", "application/json")
                .body(requestBody)
                .retrieve()
                .toEntity(new ParameterizedTypeReference<>() {
                });

        Boolean deleted = response.getBody() != null ? response.getBody().getData() : null;

        log.info("Successfully deleted employee by id: {}", id);
        return Boolean.TRUE.equals(deleted);
    }
}
