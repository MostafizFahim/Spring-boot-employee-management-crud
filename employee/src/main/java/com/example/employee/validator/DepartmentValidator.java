package com.example.employee.validator;

import com.example.employee.entity.Department;
import com.example.employee.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

@Component
@RequiredArgsConstructor
public class DepartmentValidator implements Validator {

    private final DepartmentService departmentService;

    @Override
    public boolean supports(Class<?> clazz) {
        return Department.class.equals(clazz);
    }

    @Override
    public void validate(Object target, Errors errors) {
        Department department = (Department) target;

        if (department.getId() == null &&
                departmentService.existsByName(department.getName())) {
            errors.rejectValue("name", "error.department",
                    "Department name already exists");
        }
    }
}