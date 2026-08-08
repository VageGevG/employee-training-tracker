package com.example.trainingtracker.service.impl;

import com.example.trainingtracker.domain.entity.Employee;
import com.example.trainingtracker.domain.entity.EmployeeTraining;
import com.example.trainingtracker.domain.entity.TrainingCourse;
import com.example.trainingtracker.domain.enums.TrainingStatus;
import com.example.trainingtracker.exception.DuplicateTrainingAssignmentException;
import com.example.trainingtracker.exception.EmployeeNotFoundException;
import com.example.trainingtracker.exception.InactiveEmployeeException;
import com.example.trainingtracker.exception.InactiveTrainingCourseException;
import com.example.trainingtracker.exception.TrainingCourseNotFoundException;
import com.example.trainingtracker.repository.EmployeeTrainingRepository;
import com.example.trainingtracker.service.EmployeeService;
import com.example.trainingtracker.service.EmployeeTrainingService;
import com.example.trainingtracker.service.TrainingCourseService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class EmployeeTrainingServiceImpl implements EmployeeTrainingService {

    private final EmployeeTrainingRepository trainingRepository;
    private final EmployeeService employeeService;
    private final TrainingCourseService courseService;

    public EmployeeTrainingServiceImpl(EmployeeTrainingRepository trainingRepository,
                                       EmployeeService employeeService,
                                       TrainingCourseService courseService) {
        this.trainingRepository = trainingRepository;
        this.employeeService = employeeService;
        this.courseService = courseService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeTraining> findAll() {
        return trainingRepository.findAllWithDetails();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeTraining> findByFilters(Long employeeId, Long courseId,
                                                 TrainingStatus status, Boolean overdue) {
        LocalDate now = LocalDate.now();
        return trainingRepository.findByFilters(employeeId, courseId, status, overdue, now);
    }

    @Override
    public List<EmployeeTraining> assignCourses(Long employeeId, List<Long> courseIds)
            throws EmployeeNotFoundException, InactiveEmployeeException,
            TrainingCourseNotFoundException, InactiveTrainingCourseException,
            DuplicateTrainingAssignmentException {

        Employee employee = employeeService.findById(employeeId);

        if (!employee.isActive()) {
            throw new InactiveEmployeeException(employee.getFullName());
        }

        List<TrainingCourse> courses = new ArrayList<>();
        for (Long courseId : courseIds) {
            TrainingCourse course = courseService.findById(courseId);
            if (!course.isActive()) {
                throw new InactiveTrainingCourseException(course.getName());
            }
            courses.add(course);
        }

        List<EmployeeTraining> created = new ArrayList<>();
        for (TrainingCourse course : courses) {
            trainingRepository.findByEmployeeAndTrainingCourse(employee, course)
                    .ifPresent(et -> {
                        // Check if the existing assignment is still "active" (not completed)
                        if (et.getStatus() != TrainingStatus.COMPLETED) {
                            throw new DuplicateTrainingAssignmentException(
                                    employee.getFullName(), course.getName());
                        }
                        // If previously completed, we allow re-assignment below
                    });

            LocalDate today = LocalDate.now();
            LocalDate dueDate = today.plusDays(course.getDueDays());

            EmployeeTraining newTraining = new EmployeeTraining(employee, course, today, dueDate);
            created.add(trainingRepository.save(newTraining));
        }

        return created;
    }

    @Override
    public EmployeeTraining markCompleted(Long trainingId) throws EmployeeNotFoundException {
        EmployeeTraining training = findTraining(trainingId);
        training.setStatus(TrainingStatus.COMPLETED);
        training.setCompletedDate(LocalDate.now());
        return trainingRepository.save(training);
    }

    @Override
    public EmployeeTraining markInProgress(Long trainingId) throws EmployeeNotFoundException {
        EmployeeTraining training = findTraining(trainingId);
        training.setStatus(TrainingStatus.IN_PROGRESS);
        return trainingRepository.save(training);
    }

    private EmployeeTraining findTraining(Long id) throws EmployeeNotFoundException {
        return trainingRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
    }
}
