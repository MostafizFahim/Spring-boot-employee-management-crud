package com.example.employee.config;

import com.example.employee.entity.Department;
import com.example.employee.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DepartmentConverter implements Converter<String, Department> {

    private final DepartmentRepository departmentRepository;

    @Override
    public Department convert(String id) {
        if (id == null || id.isBlank()) return null;
        return departmentRepository.findById(Long.parseLong(id))
                .orElse(null);
    }
}