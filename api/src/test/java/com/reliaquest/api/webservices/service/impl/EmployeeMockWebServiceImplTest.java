package com.reliaquest.api.webservices.service.impl;

import com.reliaquest.api.webservices.model.CreateEmployeeRequest;
import com.reliaquest.api.webservices.model.MockApiResponse;
import com.reliaquest.api.webservices.model.MockEmployee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class EmployeeMockWebServiceImplTest {

    private RestTemplate restTemplate;
    private EmployeeMockWebServiceImpl service;

    @BeforeEach
    void setUp() {
        restTemplate = mock(RestTemplate.class);
        service = new EmployeeMockWebServiceImpl(restTemplate);
    }

    @Test
    void testFindAll_Success() {
        MockEmployee emp1 = new MockEmployee("1", "tim", 5000, 30, "engineer", "xyz@gmail.com");
        MockEmployee emp2 = new MockEmployee("2", "xyz", 6000, 28, "QA", "xyz@gmail.com");
        MockApiResponse<MockEmployee[]> responseBody = new MockApiResponse<>();
        responseBody.setData(new MockEmployee[]{emp1, emp2});
        ResponseEntity<MockApiResponse<MockEmployee[]>> responseEntity = new ResponseEntity<>(responseBody, HttpStatus.OK);

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.GET),
                isNull(),
                any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        List<MockEmployee> result = service.findAll();
        assertEquals(2, result.size());
        assertEquals("tim", result.get(0).getName());
    }

    @Test
    void testFindById_Found() {
        MockEmployee emp = new MockEmployee("1", "tim", 5000, 30, "engineer", "xyz@gmail.com");
        MockApiResponse<MockEmployee> responseBody = new MockApiResponse<>();
        responseBody.setData(emp);
        ResponseEntity<MockApiResponse<MockEmployee>> responseEntity = new ResponseEntity<>(responseBody, HttpStatus.OK);

        when(restTemplate.exchange(
                contains("/1"),
                eq(HttpMethod.GET),
                isNull(),
                any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        Optional<MockEmployee> result = service.findById("1");
        assertTrue(result.isPresent());
        assertEquals("tim", result.get().getName());
    }

    @Test
    void testFindById_NotFound() {
        when(restTemplate.exchange(
                contains("/99"),
                eq(HttpMethod.GET),
                isNull(),
                any(ParameterizedTypeReference.class)
        )).thenThrow(HttpClientErrorException.NotFound.class);

        Optional<MockEmployee> result = service.findById("99");
        assertTrue(result.isEmpty());
    }

    @Test
    void testCreateEmployee_Success() {
        CreateEmployeeRequest request = new CreateEmployeeRequest();
        request.setName("tim");
        request.setSalary(5000);
        request.setAge(30);
        request.setTitle("manager");

        MockEmployee emp = new MockEmployee("1", "tim", 5000, 30, "engineer","xyz@gmail.com");
        MockApiResponse<MockEmployee> responseBody = new MockApiResponse<>();
        responseBody.setData(emp);
        ResponseEntity<MockApiResponse<MockEmployee>> responseEntity = new ResponseEntity<>(responseBody, HttpStatus.OK);

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        MockEmployee result = service.createEmployee(request);
        assertEquals("tim", result.getName());
        assertEquals(5000, result.getSalary());
    }

    @Test
    void testDeleteEmployee_Success() {
        MockEmployee emp = new MockEmployee("1", "tim", 5000, 30, "engineer","xyz@gmail.com");
        MockApiResponse<Boolean> responseBody = new MockApiResponse<>();
        responseBody.setData(true);
        ResponseEntity<MockApiResponse<Boolean>> responseEntity = new ResponseEntity<>(responseBody, HttpStatus.OK);

        when(restTemplate.exchange(
                anyString(),
                eq(HttpMethod.DELETE),
                any(HttpEntity.class),
                any(ParameterizedTypeReference.class)
        )).thenReturn(responseEntity);

        boolean result = service.deleteEmployee("tim");
        assertTrue(result);
    }

    private Object callFallback(String methodName, Object... args) throws Exception {
        Class<?>[] paramTypes = Arrays.stream(args)
                .map(Object::getClass)
                .toArray(Class<?>[]::new);
        Method method = service.getClass().getDeclaredMethod(methodName, paramTypes);
        method.setAccessible(true);
        return method.invoke(service, args);
    }
}
