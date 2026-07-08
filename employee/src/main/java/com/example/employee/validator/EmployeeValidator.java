package com.example.employee.validator;

import com.example.employee.dto.EmployeeDto;
import com.example.employee.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;
import org.springframework.validation.Validator;

@Component
@RequiredArgsConstructor
public class EmployeeValidator implements Validator {

    private final EmployeeService employeeService;

    @Override
    public boolean supports(Class<?> clazz) {
        return EmployeeDto.class.equals(clazz);
    }

    @Override
    public void validate(Object target, Errors errors) {
        EmployeeDto dto = (EmployeeDto) target;

        // Only check on new employee
        if (dto.getId() == null &&
                employeeService.existsByEmail(dto.getEmail())) {
            errors.rejectValue("email", "error.employee",
                    "Email already exists");
        }
    }
}