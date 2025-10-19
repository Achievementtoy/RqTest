package com.reliaquest.api;

import com.reliaquest.api.model.CreateEmployee;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.service.EmployeeService;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ApiApplicationTest {

    private static final Logger log = LoggerFactory.getLogger(ApiApplicationTest.class);

    @Autowired
    private EmployeeService employeeService;

    @Test
    void testGetAllEmployees() {
        log.debug("Running testGetAllEmployees test.");

        List<Employee> employees = employeeService.getAllEmployees();
        assert employees != null;
        assert !employees.isEmpty();
        log.debug("Successfully fetched all employees. Employee count: {}", employees.size());
    }
    @Test
    void testCreateEmployee() {
        CreateEmployee createEmployee = new CreateEmployee();
        createEmployee.setName("Test");
        createEmployee.setSalary(10000);
        createEmployee.setAge(25);
        createEmployee.setTitle("Software Engineer");
        Employee employee = employeeService.create(createEmployee);
        assertNotNull(employee);
        log.debug("Successfully created employee. Employee: {}", employee);
    }


    @Test
    void testGetEmployeeById() {
        log.debug("Running testGetEmployeeById test.");
        List<Employee> employees = employeeService.getAllEmployees();
        assertNotNull(employees, "Employee list should not be null");
        assertFalse(employees.isEmpty(), "Employee list should not be empty");
        UUID id = employees.get(0).getId();
        Employee employee = employeeService.getEmployeeById(id.toString());
        assert employee != null;
        log.debug("Successfully fetched employee by id: {}. Employee: {}", "1", employee);
        log.debug("Finished testGetEmployeeById test.");
    }

    @Test
    void testDeleteEmployeeById() {
        log.debug("Running testDeleteEmployeeById test.");
        List<Employee> employees = employeeService.getAllEmployees();
        assertNotNull(employees, "Employee list should not be null");
        assertFalse(employees.isEmpty(), "Employee list should not be empty");
        String id = employees.get(0).getName();
        boolean deleted = employeeService.delete(id);
        assert deleted;
        log.debug("Successfully deleted employee by id: {}", id);
        log.debug("Finished testDeleteEmployeeById test.");
    }



    @Test
    void testGetEmployeesByNameSearchNoResults() {
        log.debug("Running testGetEmployeesByNameSearchNoResults test.");

        String searchFragment = "adfedadfg";

        List<Employee> searchResults = employeeService.getEmployeeByNameSearch(searchFragment);
        assertNotNull(searchResults, "Search results should not be null");
        assertTrue(searchResults.isEmpty(), "Search results should be empty for non-existent name");

        log.debug("Successfully verified empty search results for: {}", searchFragment);
        log.debug("Finished testGetEmployeesByNameSearchNoResults test.");
    }

    @Test
    void testGetEmployeesByNameSearch() {
        log.debug("Running testGetEmployeesByNameSearch test.");
        String searchFragment = "Test";
        List<Employee> searchResults = employeeService.getEmployeeByNameSearch(searchFragment);
        assertNotNull(searchResults, "Search results should not be null");
        assertFalse(searchResults.isEmpty(), "Search results should not be empty for existing name");
        log.debug("Successfully verified non-empty search results for: {}", searchFragment);
        log.debug("Finished testGetEmployeesByNameSearch test.");
    }

    @Test
    void testGetHighestSalaryOfEmployees() {
        log.debug("Running testGetHighestSalaryOfEmployees test.");
        Integer highestSalary = employeeService.getHighestSalary();
        assertNotNull(highestSalary, "Highest salary should not be null");
        assertTrue(highestSalary > 0, "Highest salary should be greater than 0");
        log.debug("Successfully fetched highest salary of employees. Highest salary: {}", highestSalary);
        log.debug("Finished testGetHighestSalaryOfEmployees test.");
    }

    @Test
    void testGetTopTenHighestEarningEmployeeNames() {
        log.debug("Running testGetTopTenHighestEarningEmployeeNames test.");
        List<String> topTenEmployeeNames = employeeService.getTopTenHighestEarningEmployeeNames();
        assertNotNull(topTenEmployeeNames, "Top ten employee names should not be null");
        assertFalse(topTenEmployeeNames.isEmpty(), "Top ten employee names should not be empty");
        assertEquals(10, topTenEmployeeNames.size(), "Top ten employee names should have 10 elements");
        log.debug("Successfully fetched top ten highest earning employee names. Employee count: {}", topTenEmployeeNames.size());
        log.debug("Finished testGetTopTenHighestEarningEmployeeNames test.");
    }


}
