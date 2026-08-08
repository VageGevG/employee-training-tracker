package com.example.trainingtracker.service;

import com.example.trainingtracker.domain.entity.Employee;
import com.example.trainingtracker.exception.DuplicateEmailException;
import com.example.trainingtracker.exception.EmployeeNotFoundException;

import java.util.List;

public interface EmployeeService {

    List<Employee> findAll();

    List<Employee> findActive();

    Employee findById(Long id) throws EmployeeNotFoundException;

    Employee create(Employee employee) throws DuplicateEmailException;

    Employee update(Employee employee) throws EmployeeNotFoundException, DuplicateEmailException;

    void deactivate(Long id) throws EmployeeNotFoundException;

    List<Employee> search(String firstName, String lastName, String email, Boolean active);
}
