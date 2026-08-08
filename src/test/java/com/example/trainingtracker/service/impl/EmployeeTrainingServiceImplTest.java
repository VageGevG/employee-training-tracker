package com.example.trainingtracker.service.impl;

import com.example.trainingtracker.domain.entity.Employee;
import com.example.trainingtracker.domain.entity.EmployeeTraining;
import com.example.trainingtracker.domain.entity.TrainingCourse;
import com.example.trainingtracker.domain.enums.TrainingStatus;
import com.example.trainingtracker.exception.DuplicateTrainingAssignmentException;
import com.example.trainingtracker.exception.InactiveEmployeeException;
import com.example.trainingtracker.exception.InactiveTrainingCourseException;
import com.example.trainingtracker.repository.EmployeeTrainingRepository;
import com.example.trainingtracker.service.EmployeeService;
import com.example.trainingtracker.service.TrainingCourseService;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("EmployeeTrainingService unit tests")
class EmployeeTrainingServiceImplTest {

    @Mock
    private EmployeeTrainingRepository trainingRepository;

    @Mock
    private EmployeeService employeeService;

    @Mock
    private TrainingCourseService courseService;

    @InjectMocks
    private EmployeeTrainingServiceImpl trainingService;

    private Employee createActiveEmployee() {
        Employee e = new Employee();
        e.setId(1L);
        e.setFirstName("John");
        e.setLastName("Doe");
        e.setEmail("john@example.com");
        e.setHireDate(LocalDate.of(2026, 1, 1));
        e.setActive(true);
        return e;
    }

    private Employee createInactiveEmployee() {
        Employee e = createActiveEmployee();
        e.setActive(false);
        return e;
    }

    private TrainingCourse createActiveCourse(int dueDays) {
        TrainingCourse c = new TrainingCourse();
        c.setId(1L);
        c.setName("Java Basics");
        c.setDescription("Learn Java");
        c.setDueDays(dueDays);
        c.setActive(true);
        return c;
    }

    private TrainingCourse createInactiveCourse() {
        TrainingCourse c = createActiveCourse(30);
        c.setId(2L);
        c.setName("Old Course");
        c.setActive(false);
        return c;
    }

    @Nested
    @DisplayName("Course assignment")
    class AssignCoursesTests {

        @Test
        @DisplayName("should assign one course successfully with correct due date")
        void shouldAssignOneCourse() {
            Employee employee = createActiveEmployee();
            TrainingCourse course = createActiveCourse(30);

            when(employeeService.findById(1L)).thenReturn(employee);
            when(courseService.findById(1L)).thenReturn(course);
            when(trainingRepository.findByEmployeeAndTrainingCourse(employee, course))
                    .thenReturn(Optional.empty());
            when(trainingRepository.save(any(EmployeeTraining.class))).thenAnswer(inv -> {
                EmployeeTraining et = inv.getArgument(0);
                et.setId(100L);
                return et;
            });

            List<EmployeeTraining> result = trainingService.assignCourses(1L, List.of(1L));

            assertThat(result).hasSize(1);
            EmployeeTraining et = result.get(0);
            assertThat(et.getEmployee()).isEqualTo(employee);
            assertThat(et.getTrainingCourse()).isEqualTo(course);
            assertThat(et.getStatus()).isEqualTo(TrainingStatus.ASSIGNED);
            assertThat(et.getAssignedDate()).isEqualTo(LocalDate.now());
            assertThat(et.getDueDate()).isEqualTo(LocalDate.now().plusDays(30));
            assertThat(et.getCompletedDate()).isNull();
        }

        @Test
        @DisplayName("should assign multiple courses in one transaction")
        void shouldAssignMultipleCourses() {
            Employee employee = createActiveEmployee();
            TrainingCourse course1 = createActiveCourse(15);
            course1.setId(1L);
            TrainingCourse course2 = createActiveCourse(30);
            course2.setId(2L);
            course2.setName("Spring Boot");

            when(employeeService.findById(1L)).thenReturn(employee);
            when(courseService.findById(1L)).thenReturn(course1);
            when(courseService.findById(2L)).thenReturn(course2);
            when(trainingRepository.findByEmployeeAndTrainingCourse(employee, course1))
                    .thenReturn(Optional.empty());
            when(trainingRepository.findByEmployeeAndTrainingCourse(employee, course2))
                    .thenReturn(Optional.empty());
            when(trainingRepository.save(any(EmployeeTraining.class))).thenAnswer(inv -> {
                EmployeeTraining et = inv.getArgument(0);
                et.setId(et.getTrainingCourse().getId() + 100);
                return et;
            });

            List<EmployeeTraining> result = trainingService.assignCourses(1L, List.of(1L, 2L));

            assertThat(result).hasSize(2);
            assertThat(result.get(0).getDueDate()).isEqualTo(LocalDate.now().plusDays(15));
            assertThat(result.get(1).getDueDate()).isEqualTo(LocalDate.now().plusDays(30));
        }

        @Test
        @DisplayName("should throw InactiveEmployeeException for inactive employee")
        void shouldRejectInactiveEmployee() {
            Employee employee = createInactiveEmployee();
            when(employeeService.findById(1L)).thenReturn(employee);

            assertThatThrownBy(() -> trainingService.assignCourses(1L, List.of(1L)))
                    .isInstanceOf(InactiveEmployeeException.class);

            verify(courseService, never()).findById(any());
            verify(trainingRepository, never()).save(any());
        }

        @Test
        @DisplayName("should throw InactiveTrainingCourseException for inactive course")
        void shouldRejectInactiveCourse() {
            Employee employee = createActiveEmployee();
            TrainingCourse course = createInactiveCourse();

            when(employeeService.findById(1L)).thenReturn(employee);
            when(courseService.findById(2L)).thenReturn(course);

            assertThatThrownBy(() -> trainingService.assignCourses(1L, List.of(2L)))
                    .isInstanceOf(InactiveTrainingCourseException.class);

            verify(trainingRepository, never()).save(any());
        }

        @Test
        @DisplayName("should throw DuplicateTrainingAssignmentException for active duplicate")
        void shouldRejectDuplicateActiveAssignment() {
            Employee employee = createActiveEmployee();
            TrainingCourse course = createActiveCourse(30);

            EmployeeTraining existing = new EmployeeTraining(employee, course,
                    LocalDate.now().minusDays(5), LocalDate.now().plusDays(25));
            existing.setStatus(TrainingStatus.ASSIGNED);

            when(employeeService.findById(1L)).thenReturn(employee);
            when(courseService.findById(1L)).thenReturn(course);
            when(trainingRepository.findByEmployeeAndTrainingCourse(employee, course))
                    .thenReturn(Optional.of(existing));

            assertThatThrownBy(() -> trainingService.assignCourses(1L, List.of(1L)))
                    .isInstanceOf(DuplicateTrainingAssignmentException.class);

            verify(trainingRepository, never()).save(any());
        }

        @Test
        @DisplayName("should allow re-assignment of a previously completed course")
        void shouldAllowReassignmentOfCompletedCourse() {
            Employee employee = createActiveEmployee();
            TrainingCourse course = createActiveCourse(30);

            EmployeeTraining completedTraining = new EmployeeTraining(employee, course,
                    LocalDate.now().minusDays(40), LocalDate.now().minusDays(10));
            completedTraining.setStatus(TrainingStatus.COMPLETED);
            completedTraining.setCompletedDate(LocalDate.now().minusDays(10));

            when(employeeService.findById(1L)).thenReturn(employee);
            when(courseService.findById(1L)).thenReturn(course);
            when(trainingRepository.findByEmployeeAndTrainingCourse(employee, course))
                    .thenReturn(Optional.of(completedTraining));
            when(trainingRepository.save(any(EmployeeTraining.class))).thenAnswer(inv -> {
                EmployeeTraining et = inv.getArgument(0);
                et.setId(200L);
                return et;
            });

            List<EmployeeTraining> result = trainingService.assignCourses(1L, List.of(1L));

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getStatus()).isEqualTo(TrainingStatus.ASSIGNED);
            verify(trainingRepository).save(any(EmployeeTraining.class));
        }
    }

    @Nested
    @DisplayName("Completion")
    class CompletionTests {

        @Test
        @DisplayName("should set status to COMPLETED and set completedDate to today")
        void shouldMarkCompleted() {
            Employee employee = createActiveEmployee();
            TrainingCourse course = createActiveCourse(30);
            EmployeeTraining training = new EmployeeTraining(employee, course,
                    LocalDate.now().minusDays(5), LocalDate.now().plusDays(25));
            training.setId(1L);

            when(trainingRepository.findById(1L)).thenReturn(Optional.of(training));
            when(trainingRepository.save(any())).thenReturn(training);

            EmployeeTraining result = trainingService.markCompleted(1L);

            assertThat(result.getStatus()).isEqualTo(TrainingStatus.COMPLETED);
            assertThat(result.getCompletedDate()).isEqualTo(LocalDate.now());
        }
    }

    @Nested
    @DisplayName("In-progress")
    class InProgressTests {

        @Test
        @DisplayName("should set status to IN_PROGRESS")
        void shouldMarkInProgress() {
            Employee employee = createActiveEmployee();
            TrainingCourse course = createActiveCourse(30);
            EmployeeTraining training = new EmployeeTraining(employee, course,
                    LocalDate.now().minusDays(5), LocalDate.now().plusDays(25));
            training.setId(1L);

            when(trainingRepository.findById(1L)).thenReturn(Optional.of(training));
            when(trainingRepository.save(any())).thenReturn(training);

            EmployeeTraining result = trainingService.markInProgress(1L);

            assertThat(result.getStatus()).isEqualTo(TrainingStatus.IN_PROGRESS);
            assertThat(result.getCompletedDate()).isNull();
        }
    }

    @Nested
    @DisplayName("Overdue calculation on entity")
    class OverdueCalculationTests {

        @Test
        @DisplayName("should be overdue when not completed and past due date")
        void shouldBeOverdue() {
            Employee employee = createActiveEmployee();
            TrainingCourse course = createActiveCourse(30);
            EmployeeTraining training = new EmployeeTraining(employee, course,
                    LocalDate.now().minusDays(40), LocalDate.now().minusDays(10));

            assertThat(training.isOverdue()).isTrue();
        }

        @Test
        @DisplayName("should NOT be overdue when due date is today")
        void shouldNotBeOverdueOnDueDate() {
            Employee employee = createActiveEmployee();
            TrainingCourse course = createActiveCourse(30);
            EmployeeTraining training = new EmployeeTraining(employee, course,
                    LocalDate.now().minusDays(30), LocalDate.now());

            assertThat(training.isOverdue()).isFalse();
        }

        @Test
        @DisplayName("should NOT be overdue when completed even if past due date")
        void shouldNotBeOverdueWhenCompleted() {
            Employee employee = createActiveEmployee();
            TrainingCourse course = createActiveCourse(30);
            EmployeeTraining training = new EmployeeTraining(employee, course,
                    LocalDate.now().minusDays(40), LocalDate.now().minusDays(10));
            training.setStatus(TrainingStatus.COMPLETED);
            training.setCompletedDate(LocalDate.now().minusDays(12));

            assertThat(training.isOverdue()).isFalse();
        }
    }
}