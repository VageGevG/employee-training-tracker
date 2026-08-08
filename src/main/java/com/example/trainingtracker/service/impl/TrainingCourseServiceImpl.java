package com.example.trainingtracker.service.impl;

import com.example.trainingtracker.domain.entity.TrainingCourse;
import com.example.trainingtracker.exception.DuplicateCourseNameException;
import com.example.trainingtracker.exception.TrainingCourseNotFoundException;
import com.example.trainingtracker.repository.TrainingCourseRepository;
import com.example.trainingtracker.service.TrainingCourseService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TrainingCourseServiceImpl implements TrainingCourseService {

    private final TrainingCourseRepository courseRepository;

    public TrainingCourseServiceImpl(TrainingCourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainingCourse> findAll() {
        return courseRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainingCourse> findActive() {
        return courseRepository.findByActiveTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public TrainingCourse findById(Long id) throws TrainingCourseNotFoundException {
        return courseRepository.findById(id)
                .orElseThrow(() -> new TrainingCourseNotFoundException(id));
    }

    @Override
    public TrainingCourse create(TrainingCourse course) throws DuplicateCourseNameException {
        validateUniqueName(course.getName(), null);
        return courseRepository.save(course);
    }

    @Override
    public TrainingCourse update(TrainingCourse course) throws TrainingCourseNotFoundException, DuplicateCourseNameException {
        TrainingCourse existing = findById(course.getId());
        validateUniqueName(course.getName(), course.getId());
        existing.setName(course.getName());
        existing.setDescription(course.getDescription());
        existing.setDueDays(course.getDueDays());
        existing.setActive(course.isActive());
        return courseRepository.save(existing);
    }

    @Override
    public void deactivate(Long id) throws TrainingCourseNotFoundException {
        TrainingCourse course = findById(id);
        course.setActive(false);
        courseRepository.save(course);
    }

    private void validateUniqueName(String name, Long excludeId) {
        if (excludeId == null) {
            courseRepository.findByName(name).ifPresent(c -> {
                throw new DuplicateCourseNameException(name);
            });
        } else {
            courseRepository.findByNameAndIdNot(name, excludeId).ifPresent(c -> {
                throw new DuplicateCourseNameException(name);
            });
        }
    }
}
