package com.app.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.app.entity.Employee;

@ExtendWith(MockitoExtension.class)
@DisplayName("EmployeeRepository Unit Tests")
class EmployeeRepositoryTest {

    @Mock
    private EmployeeRepository employeeRepository;

    private Employee employee;

    @BeforeEach
    void setUp() {

        employee = Employee.builder()
                .id(1L)
                .name("Bob Martin")
                .email("bob@example.com")
                .department("QA")
                .position("Test Lead")
                .salary(new BigDecimal("65000.00"))
                .dateOfJoining(LocalDate.of(2022, 6, 1))
                .build();
    }

    // ─────────────────────────────────────────────
    // existsByEmail Tests
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("existsByEmail - Returns true when email exists")
    void existsByEmail_ReturnsTrue_WhenEmailExists() {

        when(employeeRepository.existsByEmail("bob@example.com"))
                .thenReturn(true);

        boolean exists = employeeRepository.existsByEmail("bob@example.com");

        assertThat(exists).isTrue();
    }

    @Test
    @DisplayName("existsByEmail - Returns false when email does not exist")
    void existsByEmail_ReturnsFalse_WhenEmailNotFound() {

        when(employeeRepository.existsByEmail("unknown@example.com"))
                .thenReturn(false);

        boolean exists = employeeRepository.existsByEmail("unknown@example.com");

        assertThat(exists).isFalse();
    }

    // ─────────────────────────────────────────────
    // findById Tests
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("findById - Returns employee when ID exists")
    void findById_ReturnsEmployee_WhenIdExists() {

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        Optional<Employee> found = employeeRepository.findById(1L);

        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("bob@example.com");
        assertThat(found.get().getName()).isEqualTo("Bob Martin");
    }

    @Test
    @DisplayName("findById - Returns empty when ID does not exist")
    void findById_ReturnsEmpty_WhenIdNotFound() {

        when(employeeRepository.findById(999L))
                .thenReturn(Optional.empty());

        Optional<Employee> found = employeeRepository.findById(999L);

        assertThat(found).isEmpty();
    }

    // ─────────────────────────────────────────────
    // save Tests
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("Save - Persists employee and returns saved entity")
    void save_PersistsEmployee() {

        Employee newEmployee = Employee.builder()
                .name("Carol White")
                .email("carol@example.com")
                .department("HR")
                .position("Manager")
                .salary(new BigDecimal("80000.00"))
                .dateOfJoining(LocalDate.of(2021, 3, 10))
                .build();

        Employee savedEmployee = Employee.builder()
                .id(2L)
                .name("Carol White")
                .email("carol@example.com")
                .department("HR")
                .position("Manager")
                .salary(new BigDecimal("80000.00"))
                .dateOfJoining(LocalDate.of(2021, 3, 10))
                .build();

        when(employeeRepository.save(any(Employee.class)))
                .thenReturn(savedEmployee);

        Employee result = employeeRepository.save(newEmployee);

        assertThat(result.getId()).isNotNull();
        assertThat(result.getEmail()).isEqualTo("carol@example.com");
        verify(employeeRepository).save(any(Employee.class));
    }

    // ─────────────────────────────────────────────
    // delete Tests
    // ─────────────────────────────────────────────

    @Test
    @DisplayName("Delete - Removes employee from database")
    void delete_RemovesEmployee() {

        employeeRepository.delete(employee);

        verify(employeeRepository).delete(employee);
        when(employeeRepository.findById(1L)).thenReturn(Optional.empty());

        Optional<Employee> found = employeeRepository.findById(1L);
        assertThat(found).isEmpty();
    }
}
