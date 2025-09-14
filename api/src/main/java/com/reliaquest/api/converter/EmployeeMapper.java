package com.reliaquest.api.converter;

import com.reliaquest.api.model.Employee;
import com.reliaquest.api.webservices.model.MockEmployee;

public class EmployeeMapper {
    public static Employee toApiEmployee(MockEmployee mock) {
        if (mock == null) return null;
        Employee emp = new Employee();
        emp.setId(mock.getId());
        emp.setName(mock.getName());
        emp.setSalary(mock.getSalary());
        emp.setAge(mock.getAge());
        emp.setTitle(mock.getTitle());
        emp.setEmail(mock.getEmail());
        return emp;
    }
}
