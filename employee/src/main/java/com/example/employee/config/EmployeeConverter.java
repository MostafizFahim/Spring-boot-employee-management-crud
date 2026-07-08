package com.example.employee.config;

import com.example.employee.entity.Employee;
import com.example.employee.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EmployeeConverter implements Converter<String, Employee> {

    private final EmployeeRepository employeeRepository;

    @Override
    public Employee convert(String id) {
        if (id == null || id.isBlank()) return null;
        return employeeRepository.findById(Long.parseLong(id))
                .orElse(null);
    }
}