package com.example.employee.dto;

import com.example.employee.entity.Employee;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeDto {
    private Long id;

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Ëmail is required")
    @Email(message = "Enter a valid email")
    private String email;

    @NotNull(message = "Salary is required")
    @Min(value = 0,message = "Salary must be positive")
    private Double salary;

    private Employee.Role role = Employee.Role.EMPLOYEE;

    @NotNull(message = "Department is required")
    private Long departmentId;

    private String departmentName;


}
