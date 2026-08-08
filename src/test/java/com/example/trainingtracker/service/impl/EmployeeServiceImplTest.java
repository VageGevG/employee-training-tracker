package com.example.trainingtracker.service.impl;

import com.example.trainingtracker.domain.entity.Employee;
import com.example.trainingtracker.exception.DuplicateEmailException;
import com.example.trainingtracker.exception.EmployeeNotFoundException;
import com.example.trainingtracker.repository.EmployeeRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("EmployeeService unit tests")
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee createTestEmployee(String email) {
        Employee e = new Employee();
        e.setFirstName("John");
        e.setLastName("Doe");
        e.setEmail(email);
        e.setHireDate(LocalDate.of(2026, 1, 15));
        e.setActive(true);
        return e;
    }

    @Nested
    @DisplayName("Employee creation")
    class CreateTests {

        @Test
        @DisplayName("should create employee with valid data")
        void shouldCreateEmployee() {
            Employee employee = createTestEmployee("john@example.com");
            when(employeeRepository.findByEmail("john@example.com")).thenReturn(Optional.empty());
            when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> {
                Employee e = inv.getArgument(0);
                e.setId(1L);
                return e;
            });

            Employee result = employeeService.create(employee);

            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getEmail()).isEqualTo("john@example.com");
            verify(employeeRepository).save(any(Employee.class));
        }

        @Test
        @DisplayName("should throw DuplicateEmailException when email already exists")
        void shouldRejectDuplicateEmail() {
            Employee employee = createTestEmployee("john@example.com");
            Employee existing = createTestEmployee("john@example.com");
            existing.setId(5L);
            when(employeeRepository.findByEmail("john@example.com")).thenReturn(Optional.of(existing));

            assertThatThrownBy(() -> employeeService.create(employee))
                    .isInstanceOf(DuplicateEmailException.class)
                    .hasMessageContaining("john@example.com");

            verify(employeeRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Employee update")
    class UpdateTests {

        @Test
        @DisplayName("should update employee successfully")
        void shouldUpdateEmployee() {
            Employee existing = createTestEmployee("john@example.com");
            existing.setId(1L);

            Employee updated = createTestEmployee("john_new@example.com");
            updated.setId(1L);
            updated.setFirstName("Johnny");

            when(employeeRepository.findById(1L)).thenReturn(Optional.of(existing));
            when(employeeRepository.findByEmailAndIdNot("john_new@example.com", 1L)).thenReturn(Optional.empty());
            when(employeeRepository.save(any())).thenReturn(updated);

            Employee result = employeeService.update(updated);

            assertThat(result.getFirstName()).isEqualTo("Johnny");
        }

        @Test
        @DisplayName("should throw DuplicateEmailException when updated email conflicts")
        void shouldRejectDuplicateEmailOnUpdate() {
            Employee existing = createTestEmployee("old@example.com");
            existing.setId(1L);

            Employee updated = createTestEmployee("taken@example.com");
            updated.setId(1L);

            Employee other = createTestEmployee("taken@example.com");
            other.setId(2L);

            when(employeeRepository.findById(1L)).thenReturn(Optional.of(existing));
            when(employeeRepository.findByEmailAndIdNot("taken@example.com", 1L))
                    .thenReturn(Optional.of(other));

            assertThatThrownBy(() -> employeeService.update(updated))
                    .isInstanceOf(DuplicateEmailException.class);
        }

        @Test
        @DisplayName("should throw EmployeeNotFoundException when employee not found")
        void shouldThrowNotFoundOnUpdate() {
            Employee employee = createTestEmployee("nonexistent@example.com");
            employee.setId(999L);

            when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> employeeService.update(employee))
                    .isInstanceOf(EmployeeNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("Employee deactivation")
    class DeactivateTests {

        @Test
        @DisplayName("should set active to false")
        void shouldDeactivateEmployee() {
            Employee employee = createTestEmployee("john@example.com");
            employee.setId(1L);
            employee.setActive(true);

            when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
            when(employeeRepository.save(any())).thenReturn(employee);

            employeeService.deactivate(1L);

            assertThat(employee.isActive()).isFalse();
            verify(employeeRepository).save(employee);
        }
    }
}