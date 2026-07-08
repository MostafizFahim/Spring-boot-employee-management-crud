package com.example.employee.service;

import com.example.employee.dto.DepartmentDto;
import com.example.employee.entity.Department;
import com.example.employee.exception.DuplicateDepartmentException;
import com.example.employee.exception.ResourceNotFoundException;
import com.example.employee.mapper.DepartmentMapper;
import com.example.employee.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final DepartmentMapper departmentMapper;

    public List<DepartmentDto> getAllDepartments() {
        return departmentRepository.findAllWithEmployees()
                .stream()
                .map(departmentMapper::toDto)
                .toList();

    }

    public DepartmentDto getDepartmentById(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", id));
        return departmentMapper.toDto(department);
    }

    // Used internally for relationships
    public Department getDepartmentEntityById(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", id));
    }

    public boolean existsByName(String name) {
        return departmentRepository.existsByName(name);
    }

    @Transactional
    public void saveDepartment(DepartmentDto dto) {

        Department department = new Department();
        department.setName(dto.getName());
        department.setLocation(dto.getLocation());

        try {
            departmentRepository.save(department);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateDepartmentException("Department already exists");
        }
    }

    @Transactional
    public void updateDepartment(Long id, DepartmentDto dto) {
        Department existing = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department", id));
        departmentMapper.updateEntity(dto, existing);
    }

    @Transactional
    public void deleteDepartment(Long id) {
        departmentRepository.deleteById(id);
    }
}