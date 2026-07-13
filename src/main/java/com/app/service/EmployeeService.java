package com.app.service;

import org.springframework.data.domain.Page;

import com.app.dto.request.EmployeeRequest;
import com.app.dto.response.EmployeeResponse;

public interface EmployeeService {

    EmployeeResponse createEmployee(EmployeeRequest request);

    Page<EmployeeResponse> getAllEmployees(
            int page,
            int size,
            String sortBy,
            String direction);

    EmployeeResponse getEmployeeById(Long id);

    EmployeeResponse updateEmployee(
            Long id,
            EmployeeRequest request);

    void deleteEmployee(Long id);

}