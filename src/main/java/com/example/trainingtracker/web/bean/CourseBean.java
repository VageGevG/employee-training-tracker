package com.example.trainingtracker.web.bean;

import com.example.trainingtracker.domain.entity.TrainingCourse;
import com.example.trainingtracker.exception.BusinessException;
import com.example.trainingtracker.service.TrainingCourseService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.List;

@Component
@ViewScoped
public class CourseBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private final TrainingCourseService courseService;

    private List<TrainingCourse> courses;
    private TrainingCourse selectedCourse = new TrainingCourse();
    private boolean editMode;

    public CourseBean(TrainingCourseService courseService) {
        this.courseService = courseService;
    }

    @PostConstruct
    public void init() {
        loadCourses();
    }

    public void loadCourses() {
        courses = courseService.findAll();
    }

    public void prepareAdd() {
        selectedCourse = new TrainingCourse();
        selectedCourse.setActive(true);
        editMode = false;
    }

    public void prepareEdit(TrainingCourse course) {
        this.selectedCourse = course;
        editMode = true;
    }

    public void save() {
        try {
            if (editMode) {
                courseService.update(selectedCourse);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", "Course updated successfully."));
            } else {
                courseService.create(selectedCourse);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", "Course created successfully."));
            }
            loadCourses();
        } catch (BusinessException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
        }
    }

    public void deactivate(Long courseId) {
        try {
            courseService.deactivate(courseId);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", "Course deactivated."));
            loadCourses();
        } catch (BusinessException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
        }
    }

    public List<TrainingCourse> getCourses() {
        return courses;
    }

    public TrainingCourse getSelectedCourse() {
        return selectedCourse;
    }

    public void setSelectedCourse(TrainingCourse selectedCourse) {
        this.selectedCourse = selectedCourse;
    }

    public boolean isEditMode() {
        return editMode;
    }
}
