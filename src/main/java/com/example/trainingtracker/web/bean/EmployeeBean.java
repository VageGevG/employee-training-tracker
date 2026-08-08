package com.example.trainingtracker.web.bean;

import com.example.trainingtracker.domain.entity.Employee;
import com.example.trainingtracker.exception.BusinessException;
import com.example.trainingtracker.service.EmployeeService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.List;

@Component
@ViewScoped
public class EmployeeBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private final EmployeeService employeeService;

    private List<Employee> employees;
    private Employee selectedEmployee = new Employee();
    private String searchFirstName;
    private String searchLastName;
    private String searchEmail;
    private boolean editMode;

    public EmployeeBean(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @PostConstruct
    public void init() {
        loadEmployees();
    }

    public void loadEmployees() {
        if (hasSearchCriteria()) {
            employees = employeeService.search(searchFirstName, searchLastName, searchEmail, null);
        } else {
            employees = employeeService.findAll();
        }
    }

    private boolean hasSearchCriteria() {
        return (searchFirstName != null && !searchFirstName.isBlank())
                || (searchLastName != null && !searchLastName.isBlank())
                || (searchEmail != null && !searchEmail.isBlank());
    }

    public void search() {
        loadEmployees();
    }

    public void clearSearch() {
        searchFirstName = null;
        searchLastName = null;
        searchEmail = null;
        loadEmployees();
    }

    public void prepareAdd() {
        selectedEmployee = new Employee();
        selectedEmployee.setActive(true);
        editMode = false;
    }

    public void prepareEdit(Employee employee) {
        this.selectedEmployee = employee;
        editMode = true;
    }

    public void save() {
        try {
            if (editMode) {
                employeeService.update(selectedEmployee);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", "Employee updated successfully."));
            } else {
                employeeService.create(selectedEmployee);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", "Employee created successfully."));
            }
            loadEmployees();
        } catch (BusinessException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
        }
    }

    public void deactivate(Long employeeId) {
        try {
            employeeService.deactivate(employeeId);
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO, "Success", "Employee deactivated."));
            loadEmployees();
        } catch (BusinessException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error", e.getMessage()));
        }
    }

    public List<Employee> getEmployees() {
        return employees;
    }

    public Employee getSelectedEmployee() {
        return selectedEmployee;
    }

    public void setSelectedEmployee(Employee selectedEmployee) {
        this.selectedEmployee = selectedEmployee;
    }

    public String getSearchFirstName() {
        return searchFirstName;
    }

    public void setSearchFirstName(String searchFirstName) {
        this.searchFirstName = searchFirstName;
    }

    public String getSearchLastName() {
        return searchLastName;
    }

    public void setSearchLastName(String searchLastName) {
        this.searchLastName = searchLastName;
    }

    public String getSearchEmail() {
        return searchEmail;
    }

    public void setSearchEmail(String searchEmail) {
        this.searchEmail = searchEmail;
    }

    public boolean isEditMode() {
        return editMode;
    }
}
