package com.example.trainingtracker.web.converter;

import com.example.trainingtracker.domain.entity.Employee;
import com.example.trainingtracker.service.EmployeeService;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.convert.Converter;
import jakarta.faces.convert.FacesConverter;
import org.springframework.stereotype.Component;

@Component
@FacesConverter(value = "employeeConverter", managed = true)
public class EmployeeConverter implements Converter<Employee> {

    private final EmployeeService employeeService;

    public EmployeeConverter(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @Override
    public Employee getAsObject(FacesContext context, UIComponent component, String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            Long id = Long.valueOf(value);
            return employeeService.findById(id);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Employee employee) {
        if (employee == null) {
            return "";
        }
        return String.valueOf(employee.getId());
    }
}
