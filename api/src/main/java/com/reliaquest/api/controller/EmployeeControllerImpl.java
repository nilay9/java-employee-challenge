package com.reliaquest.api.controller;

import com.reliaquest.api.model.CreateEmployee;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller implementation for Employee APIs.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/employee")
public class EmployeeControllerImpl implements IEmployeeController<Employee, CreateEmployee> {

    @Autowired
    private EmployeeService employeeService;

    /**
     * Get all employees.
     */
    @Override
    public ResponseEntity<List<Employee>> getAllEmployees() {
        log.info("Fetching all employees");
        List<Employee> employees = employeeService.getAllEmployees();
        log.debug("Total employees found: {}", employees.size());
        return ResponseEntity.ok(employees);
    }

    /**
     * get employees by name
     */
    @Override
    public ResponseEntity<List<Employee>> getEmployeesByNameSearch(String name) {
        log.info("Searching employees by name: {}", name);
        List<Employee> employees = employeeService.getEmployeesByName(name);
        log.debug("Employees matching '{}': {}", name, employees.size());
        return ResponseEntity.ok(employees);
    }

    /**
     * get single employee by id.
     */
    @Override
    public ResponseEntity<Employee> getEmployeeById(String id) {
        log.info("Fetching employee with id: {}", id);
        Employee employee = employeeService.getEmployeeById(id);
        log.debug("Employee found: {}", employee);
        return ResponseEntity.ok(employee);
    }

    /**
     * get highest salary by employees.
     */
    @Override
    public ResponseEntity<Integer> getHighestSalaryOfEmployees() {
        log.info("Fetching highest salary among employees");
        Integer highestSalary = employeeService.getHighestSalary();
        log.debug("Highest salary found: {}", highestSalary);
        return ResponseEntity.ok(highestSalary);
    }

    /**
     * get top 10 highest salary employee names.
     */
    @Override
    public ResponseEntity<List<String>> getTopTenHighestEarningEmployeeNames() {
        log.info("Fetching top 10 highest earning employee names");
        List<String> names = employeeService.getTop10HigherSalaryEmployeeNames();
        log.debug("Top 10 employees: {}", names);
        return ResponseEntity.ok(names);
    }

    /**
     * create new employee.
     */
    @Override
    public ResponseEntity<Employee> createEmployee(@Valid @RequestBody CreateEmployee employeeInput) {
        log.info("Creating employee with name: {}", employeeInput.getName());
        Employee created = employeeService.createEmployee(employeeInput);
        log.debug("Employee created: {}", created);
        return ResponseEntity.ok(created);
    }

    /**
     * delete employee by id.
     */
    @Override
    public ResponseEntity<String> deleteEmployeeById(@PathVariable String id) {
        log.info("Deleting employee with id: {}", id);
        String deletedEmployeeName = employeeService.deleteEmployeeById(id);
        log.debug("Employee deleted: {}", deletedEmployeeName);
        return ResponseEntity.ok(deletedEmployeeName);
    }
}
