package com.example.employee.controller;

import com.example.employee.dto.ProfileDto;
import com.example.employee.entity.Employee;
import com.example.employee.service.DepartmentService;
import com.example.employee.service.EmployeeService;
import com.example.employee.service.LeaveRequestService;
import com.example.employee.entity.LeaveRequest;
import com.example.employee.service.UserService;
import com.example.employee.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final DepartmentService departmentService;
    private final EmployeeService employeeService;
    private final LeaveRequestService leaveRequestService;
    private final UserService userService;


    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication auth) {

        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            model.addAttribute("totalDepartments",
                    departmentService.getAllDepartments().size());
            model.addAttribute("totalEmployees",
                    employeeService.getAllEmployees().size());
            model.addAttribute("pendingLeaves",
                    leaveRequestService.getLeaveRequestsByStatus(
                            LeaveRequest.LeaveStatus.PENDING).size());
            model.addAttribute("pageTitle", "Admin Dashboard");
            return "dashboard/admin";
        }

        // Employee dashboard
        model.addAttribute("pageTitle", "My Dashboard");
        return "dashboard/employee.html";
    }

    @GetMapping("/my-profile")
    public String myProfile(Model model) {
        model.addAttribute("employee", userService.getCurrentUserProfile());
        model.addAttribute("pageTitle", "My Profile");
        return "dashboard/profile";
    }

    @GetMapping("/access-denied")
    public String accessDenied(Model model) {
        model.addAttribute("errorCode", "403");
        model.addAttribute("errorTitle", "Access Denied");
        model.addAttribute("errorMessage",
                "You do not have permission to access this page.");
        model.addAttribute("pageTitle", "Access Denied");
        return "error/error";
    }
}