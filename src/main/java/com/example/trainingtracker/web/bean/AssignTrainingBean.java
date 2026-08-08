package com.example.trainingtracker.web.bean;

import com.example.trainingtracker.domain.entity.Employee;
import com.example.trainingtracker.domain.entity.TrainingCourse;
import com.example.trainingtracker.exception.BusinessException;
import com.example.trainingtracker.service.EmployeeService;
import com.example.trainingtracker.service.EmployeeTrainingService;
import com.example.trainingtracker.service.TrainingCourseService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Component
@ViewScoped
public class AssignTrainingBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private final EmployeeTrainingService employeeTrainingService;
    private final EmployeeService employeeService;
    private final TrainingCourseService courseService;

    private List<Employee> activeEmployees;
    private List<TrainingCourse> activeCourses;
    private Employee selectedEmployee;
    private List<TrainingCourse> selectedCourses;

    public AssignTrainingBean(EmployeeTrainingService employeeTrainingService,
                              EmployeeService employeeService,
                              TrainingCourseService courseService) {
        this.employeeTrainingService = employeeTrainingService;
        this.employeeService = employeeService;
        this.courseService = courseService;
    }

    @PostConstruct
    public void init() {
        activeEmployees = employeeService.findActive();
        activeCourses = courseService.findActive();
        selectedCourses = new ArrayList<>();
    }

    public void assign() {
        if (selectedEmployee == null) {
            FacesContext.getCurrentInstance().addMessage("assignForm:employeeSelect",
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Please select an employee."));
            return;
        }
        if (selectedCourses == null || selectedCourses.isEmpty()) {
            FacesContext.getCurrentInstance().addMessage("assignForm:courseSelect",
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", "Please select at least one course."));
            return;
        }
        try {
            employeeTrainingService.assignCourses(selectedEmployee.getId(),
                    selectedCourses.stream().map(TrainingCourse::getId).toList());
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Success",
                            "Training assigned successfully."));
            selectedEmployee = null;
            selectedCourses.clear();
        } catch (BusinessException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
        }
    }

    public List<Employee> getActiveEmployees() {
        return activeEmployees;
    }

    public List<TrainingCourse> getActiveCourses() {
        return activeCourses;
    }

    public Employee getSelectedEmployee() {
        return selectedEmployee;
    }

    public void setSelectedEmployee(Employee selectedEmployee) {
        this.selectedEmployee = selectedEmployee;
    }

    public List<TrainingCourse> getSelectedCourses() {
        return selectedCourses;
    }

    public void setSelectedCourses(List<TrainingCourse> selectedCourses) {
        this.selectedCourses = selectedCourses;
    }
}
