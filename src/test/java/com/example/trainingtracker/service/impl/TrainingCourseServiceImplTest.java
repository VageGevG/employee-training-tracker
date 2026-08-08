package com.example.trainingtracker.service.impl;

import com.example.trainingtracker.domain.entity.TrainingCourse;
import com.example.trainingtracker.exception.DuplicateCourseNameException;
import com.example.trainingtracker.exception.TrainingCourseNotFoundException;
import com.example.trainingtracker.repository.TrainingCourseRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("TrainingCourseService unit tests")
class TrainingCourseServiceImplTest {

    @Mock
    private TrainingCourseRepository courseRepository;

    @InjectMocks
    private TrainingCourseServiceImpl courseService;

    private TrainingCourse createTestCourse(String name, int dueDays) {
        TrainingCourse c = new TrainingCourse();
        c.setName(name);
        c.setDescription("Description for " + name);
        c.setDueDays(dueDays);
        c.setActive(true);
        return c;
    }

    @Nested
    @DisplayName("Course creation")
    class CreateTests {

        @Test
        @DisplayName("should create course with valid data")
        void shouldCreateCourse() {
            TrainingCourse course = createTestCourse("Java Basics", 30);
            when(courseRepository.findByName("Java Basics")).thenReturn(Optional.empty());
            when(courseRepository.save(any(TrainingCourse.class))).thenAnswer(inv -> {
                TrainingCourse c = inv.getArgument(0);
                c.setId(1L);
                return c;
            });

            TrainingCourse result = courseService.create(course);

            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getName()).isEqualTo("Java Basics");
            verify(courseRepository).save(any(TrainingCourse.class));
        }

        @Test
        @DisplayName("should throw DuplicateCourseNameException when name already exists")
        void shouldRejectDuplicateName() {
            TrainingCourse course = createTestCourse("Java Basics", 30);
            TrainingCourse existing = createTestCourse("Java Basics", 15);
            existing.setId(5L);
            when(courseRepository.findByName("Java Basics")).thenReturn(Optional.of(existing));

            assertThatThrownBy(() -> courseService.create(course))
                    .isInstanceOf(DuplicateCourseNameException.class)
                    .hasMessageContaining("Java Basics");

            verify(courseRepository, never()).save(any());
        }

        @Test
        @DisplayName("should accept dueDays equal to 1 (minimum)")
        void shouldAcceptMinimumDueDays() {
            TrainingCourse course = createTestCourse("Quick Course", 1);
            when(courseRepository.findByName("Quick Course")).thenReturn(Optional.empty());
            when(courseRepository.save(any(TrainingCourse.class))).thenAnswer(inv -> {
                TrainingCourse c = inv.getArgument(0);
                c.setId(1L);
                return c;
            });

            TrainingCourse result = courseService.create(course);
            assertThat(result.getDueDays()).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("Course update")
    class UpdateTests {

        @Test
        @DisplayName("should update course successfully")
        void shouldUpdateCourse() {
            TrainingCourse existing = createTestCourse("Old Name", 30);
            existing.setId(1L);

            TrainingCourse updated = createTestCourse("New Name", 45);
            updated.setId(1L);

            when(courseRepository.findById(1L)).thenReturn(Optional.of(existing));
            when(courseRepository.findByNameAndIdNot("New Name", 1L)).thenReturn(Optional.empty());
            when(courseRepository.save(any())).thenReturn(updated);

            TrainingCourse result = courseService.update(updated);

            assertThat(result.getName()).isEqualTo("New Name");
            assertThat(result.getDueDays()).isEqualTo(45);
        }

        @Test
        @DisplayName("should throw DuplicateCourseNameException when updated name conflicts")
        void shouldRejectDuplicateNameOnUpdate() {
            TrainingCourse existing = createTestCourse("Old Name", 30);
            existing.setId(1L);

            TrainingCourse updated = createTestCourse("Taken Name", 30);
            updated.setId(1L);

            TrainingCourse other = createTestCourse("Taken Name", 10);
            other.setId(2L);

            when(courseRepository.findById(1L)).thenReturn(Optional.of(existing));
            when(courseRepository.findByNameAndIdNot("Taken Name", 1L))
                    .thenReturn(Optional.of(other));

            assertThatThrownBy(() -> courseService.update(updated))
                    .isInstanceOf(DuplicateCourseNameException.class);
        }

        @Test
        @DisplayName("should throw TrainingCourseNotFoundException when course not found")
        void shouldThrowNotFoundOnUpdate() {
            TrainingCourse course = createTestCourse("Nonexistent", 30);
            course.setId(999L);
            when(courseRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> courseService.update(course))
                    .isInstanceOf(TrainingCourseNotFoundException.class);
        }
    }

    @Nested
    @DisplayName("Course deactivation")
    class DeactivateTests {

        @Test
        @DisplayName("should set active to false")
        void shouldDeactivateCourse() {
            TrainingCourse course = createTestCourse("Java Basics", 30);
            course.setId(1L);
            course.setActive(true);

            when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
            when(courseRepository.save(any())).thenReturn(course);

            courseService.deactivate(1L);

            assertThat(course.isActive()).isFalse();
            verify(courseRepository).save(course);
        }
    }
}