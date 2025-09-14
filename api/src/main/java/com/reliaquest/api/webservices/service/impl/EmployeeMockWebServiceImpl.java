package com.reliaquest.api.webservices.service.impl;

import com.reliaquest.api.exception.EmployeeServiceUnavailableException;
import com.reliaquest.api.webservices.model.CreateEmployeeRequest;
import com.reliaquest.api.webservices.model.DeleteEmployeeRequest;
import com.reliaquest.api.webservices.model.MockApiResponse;
import com.reliaquest.api.webservices.model.MockEmployee;
import com.reliaquest.api.webservices.service.EmployeeMockWebService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@Service
public class EmployeeMockWebServiceImpl implements EmployeeMockWebService {

    private final RestTemplate restTemplate;
    private final String baseUrl = "http://localhost:8112/api/v1/employee";

    public EmployeeMockWebServiceImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * get all employees from mock service.
     * Uses CircuitBreaker, Retry, and RateLimiter for resilience.
     */
    @Override
    @CircuitBreaker(name = "mockEmployeeService", fallbackMethod = "fallbackList")
    @Retry(name = "mockEmployeeService")
    @RateLimiter(name = "mockEmployeeService")
    public List<MockEmployee> findAll() {
        log.info("Calling MockService -> GET all employees");
        ResponseEntity<MockApiResponse<MockEmployee[]>> response = restTemplate.exchange(
                baseUrl,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {}
        );
        log.debug("MockService response: {}", response);
        return Arrays.asList(Objects.requireNonNull(response.getBody()).getData());
    }

    /**
     * get single employee by id.
     */
    @Override
    @CircuitBreaker(name = "mockEmployeeService", fallbackMethod = "fallbackOptional")
    @Retry(name = "mockEmployeeService")
    @RateLimiter(name = "mockEmployeeService")
    public Optional<MockEmployee> findById(String id) {
        log.info("Calling MockService -> GET employee with id={}", id);
        try {
            ResponseEntity<MockApiResponse<MockEmployee>> response = restTemplate.exchange(
                    baseUrl + "/" + id,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<>() {}
            );
            log.debug("MockService response for id={}: {}", id, response);
            return Optional.ofNullable(Objects.requireNonNull(response.getBody()).getData());
        } catch (HttpClientErrorException.NotFound ex) {
            log.warn("Employee not found in MockService with id={}", id);
            return Optional.empty();
        }
    }

    /**
     * Create new employee in the mock service.
     */
    @Override
    @CircuitBreaker(name = "mockEmployeeService", fallbackMethod = "fallbackSingle")
    @Retry(name = "mockEmployeeService")
    @RateLimiter(name = "mockEmployeeService")
    public MockEmployee createEmployee(CreateEmployeeRequest request) {
        log.info("Calling MockService -> POST create employee with name={}", request.getName());
        HttpEntity<CreateEmployeeRequest> entity = new HttpEntity<>(request);
        ResponseEntity<MockApiResponse<MockEmployee>> response = restTemplate.exchange(
                baseUrl,
                HttpMethod.POST,
                entity,
                new ParameterizedTypeReference<>() {}
        );
        log.debug("MockService create employee response: {}", response);
        return Objects.requireNonNull(response.getBody()).getData();
    }

    /**
     * delete an employee in the mock service by name.
     */
    @Override
    @CircuitBreaker(name = "mockEmployeeService", fallbackMethod = "fallbackBoolean")
    @Retry(name = "mockEmployeeService")
    @RateLimiter(name = "mockEmployeeService")
    public boolean deleteEmployee(String employeeName) {
        log.info("Calling MockService -> DELETE employee with name={}", employeeName);
        DeleteEmployeeRequest request = new DeleteEmployeeRequest();
        request.setName(employeeName);
        HttpEntity<DeleteEmployeeRequest> entity = new HttpEntity<>(request);

        ResponseEntity<MockApiResponse<Boolean>> response = restTemplate.exchange(
                baseUrl,
                HttpMethod.DELETE,
                entity,
                new ParameterizedTypeReference<>() {}
        );

        MockApiResponse<Boolean> mockApiResponse = response.getBody();
        log.debug("MockService delete employee response: {}", mockApiResponse);
        return mockApiResponse != null && Boolean.TRUE.equals(mockApiResponse.getData());
    }

    /**
     *  fallback method for get all employees.
     */
    private List<MockEmployee> fallbackList(Throwable t) {
        log.error("FallbackList triggered due to MockService failure", t);
        throw new EmployeeServiceUnavailableException(
                "Mock service unavailable. Please try again later."
        );
    }

    /**
     *  fallback method for get employees by id.
     */
    private Optional<MockEmployee> fallbackOptional(String id, Throwable t) {
        log.error("FallbackOptional triggered for id={} due to MockService failure", id, t);
        throw new EmployeeServiceUnavailableException(
                "Mock service unavailable. Please try again later."
        );
    }

    /**
     *  fallback method for create employees.
     */
    private MockEmployee fallbackSingle(CreateEmployeeRequest request, Throwable t) {
        log.error("FallbackSingle triggered for employee={} due to MockService failure", request.getName(), t);
        throw new EmployeeServiceUnavailableException(
                "Mock service unavailable. Please try again later."
        );
    }

    /**
     *  fallback method for delete employees.
     */
    private boolean fallbackBoolean(String employeeName, Throwable t) {
        log.error("FallbackBoolean triggered for employee={} due to MockService failure", employeeName, t);
        throw new EmployeeServiceUnavailableException(
                "Mock service unavailable. Please try again later."
        );
    }

}
