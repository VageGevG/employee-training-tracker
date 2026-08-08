package com.example.trainingtracker.repository;

import com.example.trainingtracker.domain.entity.Employee;
import com.example.trainingtracker.domain.entity.EmployeeTraining;
import com.example.trainingtracker.domain.entity.TrainingCourse;
import com.example.trainingtracker.domain.enums.TrainingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeTrainingRepository extends JpaRepository<EmployeeTraining, Long> {

    List<EmployeeTraining> findByEmployee(Employee employee);

    List<EmployeeTraining> findByTrainingCourse(TrainingCourse trainingCourse);

    Optional<EmployeeTraining> findByEmployeeAndTrainingCourse(Employee employee, TrainingCourse trainingCourse);

    @Query("SELECT et FROM EmployeeTraining et " +
            "JOIN FETCH et.employee " +
            "JOIN FETCH et.trainingCourse " +
            "WHERE (:employeeId IS NULL OR et.employee.id = :employeeId) " +
            "AND (:courseId IS NULL OR et.trainingCourse.id = :courseId) " +
            "AND (:status IS NULL OR et.status = :status) " +
            "AND (:overdue IS NULL OR :overdue = false OR " +
            "     (et.completedDate IS NULL AND et.dueDate < :currentDate))")
    List<EmployeeTraining> findByFilters(@Param("employeeId") Long employeeId,
                                         @Param("courseId") Long courseId,
                                         @Param("status") TrainingStatus status,
                                         @Param("overdue") Boolean overdue,
                                         @Param("currentDate") LocalDate currentDate);

    @Query("SELECT et FROM EmployeeTraining et " +
            "JOIN FETCH et.employee " +
            "JOIN FETCH et.trainingCourse")
    List<EmployeeTraining> findAllWithDetails();
}
