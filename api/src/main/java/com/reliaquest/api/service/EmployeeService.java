package com.reliaquest.api.service;

import com.reliaquest.api.model.CreateEmployee;
import com.reliaquest.api.model.Employee;

import java.util.List;

public interface EmployeeService {

    List<Employee> getAllEmployees();
    List<Employee> getEmployeesByName(String name);
    Employee getEmployeeById(String id);
    Integer getHighestSalary();
    List<String> getTop10HigherSalaryEmployeeNames();
    Employee createEmployee(CreateEmployee employee);
    String deleteEmployeeById(String id);
}
