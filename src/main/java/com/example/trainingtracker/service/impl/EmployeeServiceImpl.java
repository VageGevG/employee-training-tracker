package com.example.trainingtracker.service.impl;

import com.example.trainingtracker.domain.entity.Employee;
import com.example.trainingtracker.exception.DuplicateEmailException;
import com.example.trainingtracker.exception.EmployeeNotFoundException;
import com.example.trainingtracker.repository.EmployeeRepository;
import com.example.trainingtracker.service.EmployeeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Employee> findAll() {
        return employeeRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Employee> findActive() {
        return employeeRepository.findByActiveTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public Employee findById(Long id) throws EmployeeNotFoundException {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
    }

    @Override
    public Employee create(Employee employee) throws DuplicateEmailException {
        validateUniqueEmail(employee.getEmail(), null);
        return employeeRepository.save(employee);
    }

    @Override
    public Employee update(Employee employee) throws EmployeeNotFoundException, DuplicateEmailException {
        Employee existing = findById(employee.getId());
        validateUniqueEmail(employee.getEmail(), employee.getId());
        existing.setFirstName(employee.getFirstName());
        existing.setLastName(employee.getLastName());
        existing.setEmail(employee.getEmail());
        existing.setHireDate(employee.getHireDate());
        existing.setActive(employee.isActive());
        return employeeRepository.save(existing);
    }

    @Override
    public void deactivate(Long id) throws EmployeeNotFoundException {
        Employee employee = findById(id);
        employee.setActive(false);
        employeeRepository.save(employee);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Employee> search(String firstName, String lastName, String email, Boolean active) {
        return employeeRepository.search(firstName, lastName, email, active);
    }

    private void validateUniqueEmail(String email, Long excludeId) {
        if (excludeId == null) {
            employeeRepository.findByEmail(email).ifPresent(e -> {
                throw new DuplicateEmailException(email);
            });
        } else {
            employeeRepository.findByEmailAndIdNot(email, excludeId).ifPresent(e -> {
                throw new DuplicateEmailException(email);
            });
        }
    }
}
