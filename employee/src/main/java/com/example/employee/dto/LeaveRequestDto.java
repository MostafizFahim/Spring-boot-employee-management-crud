package com.example.employee.dto;

import com.example.employee.entity.LeaveRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LeaveRequestDto {

    private Long id;

    @NotNull(message = "Employee is required")
    private Long employeeId;

    private String employeeName;     // for display only

    @NotNull(message = "Leave type is required")
    private LeaveRequest.LeaveType type;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    private LocalDate endDate;

    @NotBlank(message = "Reason is required")
    private String reason;

    private LeaveRequest.LeaveStatus status = LeaveRequest.LeaveStatus.PENDING;
}