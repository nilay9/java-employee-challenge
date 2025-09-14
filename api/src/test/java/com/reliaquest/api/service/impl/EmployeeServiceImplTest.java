package com.reliaquest.api.service.impl;

import com.reliaquest.api.exception.EmployeeDeletionException;
import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.model.CreateEmployee;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.webservices.model.CreateEmployeeRequest;
import com.reliaquest.api.webservices.model.MockEmployee;
import com.reliaquest.api.webservices.service.EmployeeMockWebService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmployeeServiceImplTest {

    private EmployeeMockWebService webService;
    private EmployeeServiceImpl service;

    @BeforeEach
    void setUp() {
        webService = mock(EmployeeMockWebService.class);
        service = new EmployeeServiceImpl(webService);
    }

    @Test
    void testGetAllEmployees() {
        when(webService.findAll()).thenReturn(
                List.of(new MockEmployee("1", "tim", 1000, 25, "engineer","ayy@gmail.com"))
        );

        List<Employee> employees = service.getAllEmployees();

        assertEquals(1, employees.size());
        assertEquals("tim", employees.get(0).getName());
    }

    @Test
    void testGetEmployeesByName_Found() {
        when(webService.findAll()).thenReturn(
                List.of(
                        new MockEmployee("1", "loyd", 1000, 25, "engineer","xyz@gmail.com"),
                        new MockEmployee("2", "tim", 2000, 30, "QA","xyz@gmail.com")
                )
        );

        List<Employee> employees = service.getEmployeesByName("tim");

        assertEquals(1, employees.size());
        assertEquals("tim", employees.get(0).getName());
    }

    @Test
    void testGetEmployeeById_Found() {
        MockEmployee mock = new MockEmployee("1", "xyz", 1000, 25, "engineer","ayy@gmail.com");
        when(webService.findById("1")).thenReturn(Optional.of(mock));

        Employee employee = service.getEmployeeById("1");

        assertEquals("xyz", employee.getName());
    }

    @Test
    void testGetEmployeeById_NotFound() {
        when(webService.findById("99")).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class,
                () -> service.getEmployeeById("99"));
    }

    @Test
    void testGetHighestSalary_Found() {
        when(webService.findAll()).thenReturn(
                Arrays.asList(
                        new MockEmployee("1", "rak", 2000, 25, "engineer","ayy@gmail.com"),
                        new MockEmployee("1", "abb", 1000, 25, "engineer","ayy@gmail.com")
                )
        );

        Integer highest = service.getHighestSalary();

        assertEquals(2000, highest);
    }

    @Test
    void testGetHighestSalary_Empty() {
        when(webService.findAll()).thenReturn(List.of());

        Integer highest = service.getHighestSalary();

        assertEquals(0, highest);
    }

    @Test
    void testGetTop10HigherSalaryEmployeeNames() {
        when(webService.findAll()).thenReturn(
                Arrays.asList(
                        new MockEmployee("1", "rak", 1000, 25, "engineer","ayy@gmail.com"),
                        new MockEmployee("1", "sus", 3000, 25, "Manager","ayy@gmail.com"),
                        new MockEmployee("1", "xyz", 1000, 25, "engineer","ayy@gmail.com")
                )
        );

        List<String> topNames = service.getTop10HigherSalaryEmployeeNames();

        assertEquals(3, topNames.size());
        assertEquals("sus", topNames.get(0)); // highest salary first
    }

    @Test
    void testCreateEmployee() {
        CreateEmployee input = new CreateEmployee();
        input.setName("sid");
        input.setSalary(1500);
        input.setAge(25);
        input.setTitle("engineer");

        MockEmployee mockCreated = new MockEmployee("1", "sid", 1000, 25, "engineer","ayy@gmail.com");

        when(webService.createEmployee(any(CreateEmployeeRequest.class))).thenReturn(mockCreated);

        Employee created = service.createEmployee(input);

        assertEquals("sid", created.getName());

        // Verify mapping input → request
        ArgumentCaptor<CreateEmployeeRequest> captor = ArgumentCaptor.forClass(CreateEmployeeRequest.class);
        verify(webService).createEmployee(captor.capture());
        assertEquals("sid", captor.getValue().getName());
        assertEquals(1500, captor.getValue().getSalary());
    }

    @Test
    void testDeleteEmployeeById_Success() {
        MockEmployee mock = new MockEmployee("1", "xyz", 1000, 25, "engineer","ayy@gmail.com");
        when(webService.findById("1")).thenReturn(Optional.of(mock));
        when(webService.deleteEmployee("xyz")).thenReturn(true);

        String deletedName = service.deleteEmployeeById("1");

        assertEquals("xyz", deletedName);
    }

    @Test
    void testDeleteEmployeeById_Failure() {
        MockEmployee mock = new MockEmployee("1", "sid", 1000, 25, "engineer","ayy@gmail.com");
        when(webService.findById("1")).thenReturn(Optional.of(mock));
        when(webService.deleteEmployee("sid")).thenReturn(false);

        assertThrows(EmployeeDeletionException.class,
                () -> service.deleteEmployeeById("1"));
    }
}
