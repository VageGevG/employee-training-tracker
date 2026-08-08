package com.example.trainingtracker.service;

import com.example.trainingtracker.domain.entity.TrainingCourse;
import com.example.trainingtracker.exception.DuplicateCourseNameException;
import com.example.trainingtracker.exception.TrainingCourseNotFoundException;

import java.util.List;

public interface TrainingCourseService {

    List<TrainingCourse> findAll();

    List<TrainingCourse> findActive();

    TrainingCourse findById(Long id) throws TrainingCourseNotFoundException;

    TrainingCourse create(TrainingCourse course) throws DuplicateCourseNameException;

    TrainingCourse update(TrainingCourse course) throws TrainingCourseNotFoundException, DuplicateCourseNameException;

    void deactivate(Long id) throws TrainingCourseNotFoundException;
}
