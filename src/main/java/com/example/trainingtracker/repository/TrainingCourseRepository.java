package com.example.trainingtracker.repository;

import com.example.trainingtracker.domain.entity.TrainingCourse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TrainingCourseRepository extends JpaRepository<TrainingCourse, Long> {

    Optional<TrainingCourse> findByName(String name);

    Optional<TrainingCourse> findByNameAndIdNot(String name, Long id);

    List<TrainingCourse> findByActiveTrue();
}
