package com.reliaquest.api.webservices.service;

import com.reliaquest.api.webservices.model.CreateEmployeeRequest;
import com.reliaquest.api.webservices.model.MockEmployee;

import java.util.List;
import java.util.Optional;

public interface EmployeeMockWebService {
    List<MockEmployee> findAll();
    Optional<MockEmployee> findById(String id);
    MockEmployee createEmployee(CreateEmployeeRequest request);
    boolean deleteEmployee(String employeeName);
}
