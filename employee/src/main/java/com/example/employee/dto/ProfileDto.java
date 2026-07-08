package com.example.employee.dto;

import com.example.employee.entity.Employee;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProfileDto {

    private String name;
    private String email;
    private Double salary;
    private Employee.Role role;
    private String departmentName;
}