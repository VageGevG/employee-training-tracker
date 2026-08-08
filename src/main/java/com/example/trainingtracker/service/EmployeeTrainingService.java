package com.example.trainingtracker.service;

import com.example.trainingtracker.domain.entity.EmployeeTraining;
import com.example.trainingtracker.domain.enums.TrainingStatus;
import com.example.trainingtracker.exception.DuplicateTrainingAssignmentException;
import com.example.trainingtracker.exception.EmployeeNotFoundException;
import com.example.trainingtracker.exception.InactiveEmployeeException;
import com.example.trainingtracker.exception.InactiveTrainingCourseException;
import com.example.trainingtracker.exception.TrainingCourseNotFoundException;

import java.util.List;

public interface EmployeeTrainingService {

    List<EmployeeTraining> findAll();

    List<EmployeeTraining> findByFilters(Long employeeId, Long courseId,
                                         TrainingStatus status, Boolean overdue);

    List<EmployeeTraining> assignCourses(Long employeeId, List<Long> courseIds)
            throws EmployeeNotFoundException, InactiveEmployeeException,
            TrainingCourseNotFoundException, InactiveTrainingCourseException,
            DuplicateTrainingAssignmentException;

    EmployeeTraining markCompleted(Long trainingId)
            throws EmployeeNotFoundException;

    EmployeeTraining markInProgress(Long trainingId)
            throws EmployeeNotFoundException;
}
