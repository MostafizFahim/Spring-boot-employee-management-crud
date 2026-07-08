package com.example.employee.mapper;

import com.example.employee.dto.LeaveRequestDto;
import com.example.employee.entity.Employee;
import com.example.employee.entity.LeaveRequest;
import org.springframework.stereotype.Component;

@Component
public class LeaveRequestMapper {

    // Entity → DTO
    public LeaveRequestDto toDto(LeaveRequest leaveRequest) {
        LeaveRequestDto dto = new LeaveRequestDto();
        dto.setId(leaveRequest.getId());
        dto.setType(leaveRequest.getType());
        dto.setStartDate(leaveRequest.getStartDate());
        dto.setEndDate(leaveRequest.getEndDate());
        dto.setReason(leaveRequest.getReason());
        dto.setStatus(leaveRequest.getStatus());
        if (leaveRequest.getEmployee() != null) {
            dto.setEmployeeId(leaveRequest.getEmployee().getId());
            dto.setEmployeeName(leaveRequest.getEmployee().getName());
        }
        return dto;
    }

    // DTO → Entity (new)
    public LeaveRequest toEntity(LeaveRequestDto dto, Employee employee) {
        LeaveRequest leaveRequest = new LeaveRequest();
        leaveRequest.setType(dto.getType());
        leaveRequest.setStartDate(dto.getStartDate());
        leaveRequest.setEndDate(dto.getEndDate());
        leaveRequest.setReason(dto.getReason());
        leaveRequest.setStatus(LeaveRequest.LeaveStatus.PENDING);
        leaveRequest.setEmployee(employee);
        return leaveRequest;
    }

    // DTO → existing Entity (update)
    public void updateEntity(LeaveRequestDto dto, LeaveRequest leaveRequest,
                             Employee employee) {
        leaveRequest.setType(dto.getType());
        leaveRequest.setStartDate(dto.getStartDate());
        leaveRequest.setEndDate(dto.getEndDate());
        leaveRequest.setReason(dto.getReason());
        leaveRequest.setStatus(dto.getStatus());
        leaveRequest.setEmployee(employee);
    }
}