package com.example.trainingtracker.web.bean;

import com.example.trainingtracker.domain.entity.Employee;
import com.example.trainingtracker.domain.entity.EmployeeTraining;
import com.example.trainingtracker.domain.entity.TrainingCourse;
import com.example.trainingtracker.domain.enums.TrainingStatus;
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
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Component
@ViewScoped
public class EmployeeTrainingBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private final EmployeeTrainingService employeeTrainingService;
    private final EmployeeService employeeService;
    private final TrainingCourseService courseService;

    private List<EmployeeTraining> trainings;
    private List<Employee> allEmployees;
    private List<TrainingCourse> allCourses;
    private Employee filterEmployee;
    private TrainingCourse filterCourse;
    private TrainingStatus filterStatus;
    private boolean overdueOnly;
    private List<TrainingStatus> statuses;

    public EmployeeTrainingBean(EmployeeTrainingService employeeTrainingService,
                                EmployeeService employeeService,
                                TrainingCourseService courseService) {
        this.employeeTrainingService = employeeTrainingService;
        this.employeeService = employeeService;
        this.courseService = courseService;
    }

    @PostConstruct
    public void init() {
        allEmployees = employeeService.findAll();
        allCourses = courseService.findAll();
        statuses = Arrays.asList(TrainingStatus.values());
        loadTrainings();
    }

    public void loadTrainings() {
        trainings = employeeTrainingService.findAll();
    }

    public void search() {
        trainings = employeeTrainingService.findByFilters(
                filterEmployee != null ? filterEmployee.getId() : null,
                filterCourse != null ? filterCourse.getId() : null,
                filterStatus,
                overdueOnly);
    }

    public void markCompleted(Long trainingId) {
        try {
            employeeTrainingService.markCompleted(trainingId);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Success",
                            "Training marked as completed."));
            search();
        } catch (BusinessException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
        }
    }

    public void markInProgress(Long trainingId) {
        try {
            employeeTrainingService.markInProgress(trainingId);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Success",
                            "Training marked as in progress."));
            search();
        } catch (BusinessException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
        }
    }

    /**
     * Returns dynamic display status: if the actual status is ASSIGNED or IN_PROGRESS
     * but the assignment is overdue (completedDate == null && dueDate.isBefore(today)),
     * display as OVERDUE.
     */
    public String getDisplayStatus(EmployeeTraining training) {
        if (training.getStatus() == TrainingStatus.COMPLETED) {
            return "Completed";
        }
        if (training.getCompletedDate() == null
                && training.getDueDate() != null
                && training.getDueDate().isBefore(LocalDate.now())) {
            return "Overdue";
        }
        return training.getStatus().name().charAt(0)
                + training.getStatus().name().substring(1).toLowerCase().replace('_', ' ');
    }

    public List<EmployeeTraining> getTrainings() {
        return trainings;
    }

    public List<Employee> getAllEmployees() {
        return allEmployees;
    }

    public List<TrainingCourse> getAllCourses() {
        return allCourses;
    }

    public Employee getFilterEmployee() {
        return filterEmployee;
    }

    public void setFilterEmployee(Employee filterEmployee) {
        this.filterEmployee = filterEmployee;
    }

    public TrainingCourse getFilterCourse() {
        return filterCourse;
    }

    public void setFilterCourse(TrainingCourse filterCourse) {
        this.filterCourse = filterCourse;
    }

    public TrainingStatus getFilterStatus() {
        return filterStatus;
    }

    public void setFilterStatus(TrainingStatus filterStatus) {
        this.filterStatus = filterStatus;
    }

    public boolean isOverdueOnly() {
        return overdueOnly;
    }

    public void setOverdueOnly(boolean overdueOnly) {
        this.overdueOnly = overdueOnly;
    }

    public List<TrainingStatus> getStatuses() {
        return statuses;
    }
}
