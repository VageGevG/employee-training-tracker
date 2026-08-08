package com.example.trainingtracker.web.converter;

import com.example.trainingtracker.domain.entity.TrainingCourse;
import com.example.trainingtracker.service.TrainingCourseService;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;
import org.springframework.stereotype.Component;

@Component
@FacesConverter(value = "trainingCourseConverter", managed = true)
public class TrainingCourseConverter implements Converter<TrainingCourse> {

    private final TrainingCourseService courseService;

    public TrainingCourseConverter(TrainingCourseService courseService) {
        this.courseService = courseService;
    }

    @Override
    public TrainingCourse getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            Long id = Long.valueOf(value);
            return courseService.findById(id);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, TrainingCourse course) {
        if (course == null) {
            return "";
        }
        return String.valueOf(course.getId());
    }
}
