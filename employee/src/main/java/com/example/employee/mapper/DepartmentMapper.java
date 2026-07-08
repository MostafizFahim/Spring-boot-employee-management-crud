package com.example.employee.mapper;

import com.example.employee.dto.DepartmentDto;
import com.example.employee.entity.Department;
import org.springframework.stereotype.Component;

@Component
public class DepartmentMapper {

    //Entity -> DTO

    public DepartmentDto toDto(Department department) {
        DepartmentDto dto = new DepartmentDto();
        dto.setId(department.getId());
        dto.setName(department.getName());
        dto.setLocation(department.getLocation());
        dto.setEmployeeCount(department.getEmployees() != null
                ? department.getEmployees().size() : 0);
        return dto;
    }

    //DTO -> Entity(new)

    public Department toEntity(DepartmentDto dto){
        Department department = new Department();
        department.setName(dto.getName());
        department.setLocation(dto.getLocation());
        return department;
    }

    //DTO -> existing Entity(Update)

    public  void updateEntity(DepartmentDto dto , Department department){
        department.setName(dto.getName());
        department.setLocation(dto.getLocation());
    }
}
