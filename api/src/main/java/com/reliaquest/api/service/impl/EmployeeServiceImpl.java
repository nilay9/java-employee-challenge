package com.reliaquest.api.service.impl;

import com.reliaquest.api.converter.EmployeeMapper;
import com.reliaquest.api.exception.EmployeeDeletionException;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.model.CreateEmployee;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.service.EmployeeService;
import com.reliaquest.api.webservices.model.CreateEmployeeRequest;
import com.reliaquest.api.webservices.model.MockEmployee;
import com.reliaquest.api.webservices.service.EmployeeMockWebService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeMockWebService webService;

    public EmployeeServiceImpl(EmployeeMockWebService webService) {
        this.webService = webService;
    }

    /**
     * get all employees from the MockService and convert them to API Employee objects.
     */
    @Override
    public List<Employee> getAllEmployees() {
        log.info("Fetching all employees from MockService");
        List<Employee> employees = webService.findAll().stream()
                .map(EmployeeMapper::toApiEmployee)
                .collect(Collectors.toList());
        log.debug("Total employees fetched: {}", employees.size());
        return employees;
    }

    /**
     * get employees by name
     */
    @Override
    public List<Employee> getEmployeesByName(String name) {
        log.info("Searching employees with name containing '{}'", name);
        List<Employee> employees = webService.findAll().stream()
                .map(EmployeeMapper::toApiEmployee)
                .filter(emp -> emp.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
        log.debug("Employees found matching '{}': {}", name, employees.size());
        return employees;
    }

    /**
     * get employee by id, or throw EmployeeNotFoundException if not present.
     */
    @Override
    public Employee getEmployeeById(String id) {
        log.info("Fetching employee by id={}", id);
        MockEmployee mock = webService.findById(id)
                .orElseThrow(() -> {
                    log.warn("Employee not found with id={}", id);
                    return new EmployeeNotFoundException("Employee not found with id: " + id);
                });
        Employee employee = EmployeeMapper.toApiEmployee(mock);
        log.debug("Employee found: {}", employee);
        return employee;
    }

    /**
     * get highest salary by employees.
     */
    @Override
    public Integer getHighestSalary() {
        log.info("Fetching highest salary from employees");
        Integer highestSalary = webService.findAll().stream()
                .map(MockEmployee::getSalary)
                .max(Integer::compareTo)
                .orElse(0);
        log.debug("Highest salary found: {}", highestSalary);
        return highestSalary;
    }

    /**
     * get top 10 highest-salary employees
     */
    @Override
    public List<String> getTop10HigherSalaryEmployeeNames() {
        log.info("Fetching top 10 highest earning employee names");
        List<String> topNames = webService.findAll().stream()
                .sorted(Comparator.comparing(MockEmployee::getSalary).reversed())
                .limit(10)
                .map(MockEmployee::getName)
                .collect(Collectors.toList());
        log.debug("Top 10 highest earning employees: {}", topNames);
        return topNames;
    }

    /**
     * Create new employee
     */
    @Override
    public Employee createEmployee(CreateEmployee input) {
        log.info("Creating new employee with name={}", input.getName());
        CreateEmployeeRequest request = new CreateEmployeeRequest();
        request.setName(input.getName());
        request.setSalary(input.getSalary());
        request.setAge(input.getAge());
        request.setTitle(input.getTitle());

        MockEmployee created = webService.createEmployee(request);
        Employee employee = EmployeeMapper.toApiEmployee(created);
        log.debug("Employee created successfully: {}", employee);
        return employee;
    }

    /**
     * delete employee by id.
     */
    @Override
    public String deleteEmployeeById(String id) {
        log.info("Deleting employee with id={}", id);
        Employee employee = getEmployeeById(id);
        boolean deleted = webService.deleteEmployee(employee.getName());

        if (deleted) {
            log.info("Employee deleted successfully: {}", employee.getName());
            return employee.getName();
        } else {
            log.error("Failed to delete employee with id={}", id);
            throw new EmployeeDeletionException("Failed to delete employee with id: " + id);
        }
    }
}
