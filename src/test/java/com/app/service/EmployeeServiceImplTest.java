package com.app.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import com.app.dto.request.EmployeeRequest;
import com.app.dto.response.EmployeeResponse;
import com.app.entity.Employee;
import com.app.exception.DuplicateResourceException;
import com.app.exception.ResourceNotFoundException;
import com.app.repository.EmployeeRepository;
import com.app.service.impl.EmployeeServiceImpl;

import java.util.List;

@ExtendWith(MockitoExtension.class)
@DisplayName("EmployeeService Unit Tests")
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee employee;
    private EmployeeRequest employeeRequest;

    @BeforeEach
    void setUp() {

        employeeRequest = EmployeeRequest.builder()
                .name("Alice Smith")
                .email("alice@example.com")
                .department("Engineering")
                .position("Software Engineer")
                .salary(new BigDecimal("75000.00"))
                .dateOfJoining(LocalDate.of(2023, 1, 15))
                .build();

        employee = Employee.builder()
                .id(1L)
                .name("Alice Smith")
                .email("alice@example.com")
                .department("Engineering")
                .position("Software Engineer")
                .salary(new BigDecimal("75000.00"))
                .dateOfJoining(LocalDate.of(2023, 1, 15))
                .build();
    }

    // ─────────────────────────────────────────────
    // Create Employee Tests
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("Create Employee - Success: returns mapped response")
    void createEmployee_Success() {

        when(employeeRepository.existsByEmail(employeeRequest.getEmail()))
                .thenReturn(false);
        when(employeeRepository.save(any(Employee.class)))
                .thenReturn(employee);

        EmployeeResponse response = employeeService.createEmployee(employeeRequest);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Alice Smith");
        assertThat(response.getEmail()).isEqualTo("alice@example.com");
        assertThat(response.getDepartment()).isEqualTo("Engineering");
        assertThat(response.getPosition()).isEqualTo("Software Engineer");
        assertThat(response.getSalary()).isEqualByComparingTo("75000.00");
        assertThat(response.getDateOfJoining()).isEqualTo(LocalDate.of(2023, 1, 15));

        verify(employeeRepository).save(any(Employee.class));
    }

    @Test
    @DisplayName("Create Employee - Failure: duplicate email throws DuplicateResourceException")
    void createEmployee_DuplicateEmail_ThrowsException() {

        when(employeeRepository.existsByEmail(employeeRequest.getEmail()))
                .thenReturn(true);

        assertThatThrownBy(() -> employeeService.createEmployee(employeeRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessage("Employee email already exists.");

        verify(employeeRepository, never()).save(any(Employee.class));
    }

    // ─────────────────────────────────────────────
    // Get All Employees Tests
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("Get All Employees - Success: returns paginated response")
    void getAllEmployees_Success() {

        Page<Employee> employeePage = new PageImpl<>(List.of(employee));

        when(employeeRepository.findAll(any(Pageable.class)))
                .thenReturn(employeePage);

        Page<EmployeeResponse> result =
                employeeService.getAllEmployees(0, 5, "id", "asc");

        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getEmail())
                .isEqualTo("alice@example.com");

        verify(employeeRepository).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("Get All Employees - Empty: returns empty page")
    void getAllEmployees_Empty() {

        when(employeeRepository.findAll(any(Pageable.class)))
                .thenReturn(Page.empty());

        Page<EmployeeResponse> result =
                employeeService.getAllEmployees(0, 5, "id", "asc");

        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(0);
    }

    @Test
    @DisplayName("Get All Employees - Descending sort works correctly")
    void getAllEmployees_DescSort() {

        Page<Employee> employeePage = new PageImpl<>(List.of(employee));

        when(employeeRepository.findAll(any(Pageable.class)))
                .thenReturn(employeePage);

        Page<EmployeeResponse> result =
                employeeService.getAllEmployees(0, 5, "name", "desc");

        assertThat(result.getContent()).hasSize(1);
    }

    // ─────────────────────────────────────────────
    // Get Employee By ID Tests
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("Get Employee By ID - Success: returns correct employee")
    void getEmployeeById_Success() {

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        EmployeeResponse response = employeeService.getEmployeeById(1L);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Alice Smith");

        verify(employeeRepository).findById(1L);
    }

    @Test
    @DisplayName("Get Employee By ID - Failure: invalid ID throws ResourceNotFoundException")
    void getEmployeeById_NotFound_ThrowsException() {

        when(employeeRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.getEmployeeById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Employee not found with ID : 99");
    }

    // ─────────────────────────────────────────────
    // Update Employee Tests
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("Update Employee - Success: fields are updated correctly")
    void updateEmployee_Success() {

        EmployeeRequest updateRequest = EmployeeRequest.builder()
                .name("Alice Johnson")
                .email("alice@example.com")   // same email — no conflict
                .department("Product")
                .position("Senior Engineer")
                .salary(new BigDecimal("90000.00"))
                .dateOfJoining(LocalDate.of(2023, 1, 15))
                .build();

        Employee updatedEmployee = Employee.builder()
                .id(1L)
                .name("Alice Johnson")
                .email("alice@example.com")
                .department("Product")
                .position("Senior Engineer")
                .salary(new BigDecimal("90000.00"))
                .dateOfJoining(LocalDate.of(2023, 1, 15))
                .build();

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(any(Employee.class))).thenReturn(updatedEmployee);

        EmployeeResponse response = employeeService.updateEmployee(1L, updateRequest);

        assertThat(response.getName()).isEqualTo("Alice Johnson");
        assertThat(response.getDepartment()).isEqualTo("Product");
        assertThat(response.getSalary()).isEqualByComparingTo("90000.00");

        verify(employeeRepository).save(any(Employee.class));
    }

    @Test
    @DisplayName("Update Employee - Failure: employee not found throws ResourceNotFoundException")
    void updateEmployee_NotFound_ThrowsException() {

        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.updateEmployee(99L, employeeRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Employee not found with ID : 99");

        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    @DisplayName("Update Employee - Failure: changed email already in use throws DuplicateResourceException")
    void updateEmployee_NewEmailAlreadyExists_ThrowsException() {

        EmployeeRequest updateRequest = EmployeeRequest.builder()
                .name("Alice Smith")
                .email("taken@example.com")   // different email that already exists
                .department("Engineering")
                .position("Software Engineer")
                .salary(new BigDecimal("75000.00"))
                .dateOfJoining(LocalDate.of(2023, 1, 15))
                .build();

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(employeeRepository.existsByEmail("taken@example.com")).thenReturn(true);

        assertThatThrownBy(() -> employeeService.updateEmployee(1L, updateRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessage("Employee email already exists.");

        verify(employeeRepository, never()).save(any(Employee.class));
    }

    // ─────────────────────────────────────────────
    // Delete Employee Tests
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("Delete Employee - Success: employee is deleted")
    void deleteEmployee_Success() {

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        employeeService.deleteEmployee(1L);

        verify(employeeRepository).delete(employee);
    }

    @Test
    @DisplayName("Delete Employee - Failure: invalid ID throws ResourceNotFoundException")
    void deleteEmployee_NotFound_ThrowsException() {

        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.deleteEmployee(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Employee not found with ID : 99");

        verify(employeeRepository, never()).delete(any(Employee.class));
    }
}
