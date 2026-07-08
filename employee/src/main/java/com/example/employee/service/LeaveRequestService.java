package com.example.employee.service;

import com.example.employee.dto.LeaveRequestDto;
import com.example.employee.entity.Employee;
import com.example.employee.entity.LeaveRequest;
import com.example.employee.exception.ResourceNotFoundException;
import com.example.employee.mapper.LeaveRequestMapper;
import com.example.employee.repository.LeaveRequestRepository;
import com.example.employee.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LeaveRequestService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeeService employeeService;
    private final LeaveRequestMapper leaveRequestMapper;
    private final SecurityUtils securityUtils;

    public List<LeaveRequestDto> getAllLeaveRequests() {
        return leaveRequestRepository.findAll()
                .stream()
                .map(leaveRequestMapper::toDto)
                .toList();
    }

    public List<LeaveRequestDto> getMyLeaveRequests() {
        Long employeeId = securityUtils.getCurrentEmployeeId();
        return leaveRequestRepository.findByEmployeeId(employeeId)
                .stream()
                .map(leaveRequestMapper::toDto)
                .toList();
    }

    public LeaveRequestDto getLeaveRequestById(Long id) {
        LeaveRequest leaveRequest = leaveRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Leave request", id));
        return leaveRequestMapper.toDto(leaveRequest);
    }

    // Used internally
    private LeaveRequest getLeaveRequestEntityById(Long id) {
        return leaveRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Leave request", id));
    }

    public List<LeaveRequestDto> getLeaveRequestsByStatus(
            LeaveRequest.LeaveStatus status) {
        return leaveRequestRepository.findByStatus(status)
                .stream()
                .map(leaveRequestMapper::toDto)
                .toList();
    }

    @Transactional
    public void saveLeaveRequest(LeaveRequestDto dto) {
        Employee employee;

        // EMPLOYEE — auto assign to themselves
        if (!securityUtils.isAdmin()) {
            employee = securityUtils.getCurrentUser().getEmployee();
        } else {
            employee = employeeService.getEmployeeEntityById(dto.getEmployeeId());
        }

        LeaveRequest leaveRequest = leaveRequestMapper.toEntity(dto, employee);
        leaveRequestRepository.save(leaveRequest);
    }

    @Transactional
    public void updateLeaveRequest(Long id, LeaveRequestDto dto) {
        LeaveRequest existing = getLeaveRequestEntityById(id);

        // EMPLOYEE can only edit their own PENDING leave
        if (!securityUtils.isAdmin()) {
            Long currentEmployeeId = securityUtils.getCurrentEmployeeId();
            if (!existing.getEmployee().getId().equals(currentEmployeeId)) {
                throw new AccessDeniedException(
                        "You can only edit your own leave requests");
            }
            if (!existing.getStatus().equals(LeaveRequest.LeaveStatus.PENDING)) {
                throw new AccessDeniedException(
                        "You can only edit PENDING leave requests");
            }
        }

        Employee employee;
        if (securityUtils.isAdmin()) {
            employee = employeeService.getEmployeeEntityById(dto.getEmployeeId());
        } else {
            employee = existing.getEmployee();
        }

        leaveRequestMapper.updateEntity(dto, existing, employee);
    }

    @Transactional
    public void approveLeave(Long id) {
        LeaveRequest existing = getLeaveRequestEntityById(id);
        existing.setStatus(LeaveRequest.LeaveStatus.APPROVED);
    }

    @Transactional
    public void rejectLeave(Long id) {
        LeaveRequest existing = getLeaveRequestEntityById(id);
        existing.setStatus(LeaveRequest.LeaveStatus.REJECTED);
    }

    @Transactional
    public void deleteLeaveRequest(Long id) {
        LeaveRequest existing = getLeaveRequestEntityById(id);

        if (!securityUtils.isAdmin()) {
            Long currentEmployeeId = securityUtils.getCurrentEmployeeId();
            if (!existing.getEmployee().getId().equals(currentEmployeeId)) {
                throw new AccessDeniedException(
                        "You can only delete your own leave requests");
            }
            if (!existing.getStatus().equals(LeaveRequest.LeaveStatus.PENDING)) {
                throw new AccessDeniedException(
                        "You can only delete PENDING leave requests");
            }
        }

        leaveRequestRepository.deleteById(id);
    }
}