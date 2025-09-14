package com.reliaquest.api.controller;

import com.reliaquest.api.model.CreateEmployee;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.service.EmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class EmployeeControllerImplTest {

    @Mock
    private EmployeeService employeeService;

    @InjectMocks
    private EmployeeControllerImpl employeeController;

    private Employee employee;
    private CreateEmployee createEmployee;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        employee = new Employee();
        employee.setId("1");
        employee.setName("sid");
        employee.setSalary(5000);
        employee.setAge(30);
        employee.setTitle("engineer");
        employee.setEmail("xyz@gmail.com");

        createEmployee = new CreateEmployee();
        createEmployee.setName("tim");
        createEmployee.setSalary(6000);
        createEmployee.setAge(28);
        createEmployee.setTitle("manager");
    }

    @Test
    void testGetAllEmployees() {
        when(employeeService.getAllEmployees()).thenReturn(Arrays.asList(employee));

        ResponseEntity<List<Employee>> response = employeeController.getAllEmployees();

        assertEquals(200, response.getStatusCodeValue());
        assertEquals(1, response.getBody().size());
        assertEquals("sid", response.getBody().get(0).getName());

        verify(employeeService, times(1)).getAllEmployees();
    }

    @Test
    void testGetEmployeesByNameSearch() {
        when(employeeService.getEmployeesByName("John")).thenReturn(Arrays.asList(employee));

        ResponseEntity<List<Employee>> response = employeeController.getEmployeesByNameSearch("John");

        assertEquals(200, response.getStatusCodeValue());
        assertEquals("sid", response.getBody().get(0).getName());

        verify(employeeService, times(1)).getEmployeesByName("John");
    }

    @Test
    void testGetEmployeeById() {
        when(employeeService.getEmployeeById("1")).thenReturn(employee);

        ResponseEntity<Employee> response = employeeController.getEmployeeById("1");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("sid", response.getBody().getName());

        verify(employeeService, times(1)).getEmployeeById("1");
    }

    @Test
    void testGetHighestSalaryOfEmployees() {
        when(employeeService.getHighestSalary()).thenReturn(5000);

        ResponseEntity<Integer> response = employeeController.getHighestSalaryOfEmployees();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(5000, response.getBody());

        verify(employeeService, times(1)).getHighestSalary();
    }

    @Test
    void testGetTopTenHighestEarningEmployeeNames() {
        when(employeeService.getTop10HigherSalaryEmployeeNames()).thenReturn(Arrays.asList("sid", "tim"));

        ResponseEntity<List<String>> response = employeeController.getTopTenHighestEarningEmployeeNames();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().size());
        assertTrue(response.getBody().contains("sid"));

        verify(employeeService, times(1)).getTop10HigherSalaryEmployeeNames();
    }

    @Test
    void testCreateEmployee() {
        when(employeeService.createEmployee(createEmployee)).thenReturn(employee);

        ResponseEntity<Employee> response = employeeController.createEmployee(createEmployee);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("sid", response.getBody().getName());

        verify(employeeService, times(1)).createEmployee(createEmployee);
    }

    @Test
    void testDeleteEmployeeById() {
        when(employeeService.deleteEmployeeById("1")).thenReturn("sid");

        ResponseEntity<String> response = employeeController.deleteEmployeeById("1");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("sid", response.getBody());

        verify(employeeService, times(1)).deleteEmployeeById("1");
    }
}
