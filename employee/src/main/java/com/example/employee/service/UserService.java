package com.example.employee.service;

import com.example.employee.dto.ProfileDto;
import com.example.employee.dto.RegistrationDto;
import com.example.employee.entity.Department;
import com.example.employee.entity.Employee;
import com.example.employee.entity.User;
import com.example.employee.exception.ResourceNotFoundException;
import com.example.employee.repository.DepartmentRepository;
import com.example.employee.repository.UserRepository;
import com.example.employee.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;

    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }
    public boolean existsByEmail(String email) {
        return employeeRepository.existsByEmail(email);
    }

    @Transactional
    public void registerUser(RegistrationDto dto) {

        // Guard — department must be selected
        if (dto.getDepartmentId() == null) {
            throw new ResourceNotFoundException("Please select a department");
        }

        // 1. Find department
        Department department = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));

        // 2. Create Employee
        Employee employee = new Employee();
        employee.setName(dto.getName());
        employee.setEmail(dto.getEmail());
        employee.setSalary(dto.getSalary());
        employee.setRole(Employee.Role.EMPLOYEE);
        employee.setDepartment(department);
        Employee savedEmployee = employeeRepository.save(employee);

        // 3. Create User linked to Employee
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(Employee.Role.EMPLOYEE);
        user.setEmployee(savedEmployee);
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public ProfileDto getCurrentUserProfile() {
        User user = userRepository.findByUsername(
                        SecurityContextHolder.getContext().getAuthentication().getName())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Employee employee = user.getEmployee();

        ProfileDto profileDto = new ProfileDto();
        profileDto.setName(employee.getName());
        profileDto.setEmail(employee.getEmail());
        profileDto.setSalary(employee.getSalary());
        profileDto.setRole(employee.getRole());
        profileDto.setDepartmentName(
                employee.getDepartment() != null
                        ? employee.getDepartment().getName()
                        : "N/A"
        );
        return profileDto;
    }
}