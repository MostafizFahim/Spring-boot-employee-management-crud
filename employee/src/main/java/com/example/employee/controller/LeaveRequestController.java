package com.example.employee.controller;

import com.example.employee.dto.LeaveRequestDto;
import com.example.employee.entity.LeaveRequest;
import com.example.employee.service.EmployeeService;
import com.example.employee.service.LeaveRequestService;
import com.example.employee.util.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/leaves")
@RequiredArgsConstructor
public class LeaveRequestController {

    private final LeaveRequestService leaveRequestService;
    private final EmployeeService employeeService;
    private final SecurityUtils securityUtils;

    private void populateFormData(Model model) {
        model.addAttribute("leaveTypes", LeaveRequest.LeaveType.values());
        model.addAttribute("leaveStatuses", LeaveRequest.LeaveStatus.values());
        if (securityUtils.isAdmin()) {
            model.addAttribute("employees", employeeService.getAllEmployees());
        }
    }

    @GetMapping
    public String listLeaveRequests(Model model) {
        if (securityUtils.isAdmin()) {
            model.addAttribute("leaves", leaveRequestService.getAllLeaveRequests());
        } else {
            model.addAttribute("leaves", leaveRequestService.getMyLeaveRequests());
        }
        model.addAttribute("isAdmin", securityUtils.isAdmin());
        model.addAttribute("pageTitle", "Leave Requests");
        return "leaves/list";
    }

    @GetMapping("/my")
    public String myLeaves(Model model) {
        model.addAttribute("leaves", leaveRequestService.getMyLeaveRequests());
        model.addAttribute("isAdmin", false);
        model.addAttribute("pageTitle", "My Leave Requests");
        return "leaves/list";
    }

    @GetMapping("/new")
    public String showAddForm(Model model) {
        model.addAttribute("leave", new LeaveRequestDto());
        model.addAttribute("pageTitle", "Apply Leave");
        populateFormData(model);
        return "leaves/form";
    }

    @PostMapping("/save")
    public String saveLeaveRequest(
            @Valid @ModelAttribute("leave") LeaveRequestDto dto,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("pageTitle", "Apply Leave");
            populateFormData(model);
            return "leaves/form";
        }

        leaveRequestService.saveLeaveRequest(dto);
        redirectAttributes.addFlashAttribute("successMessage",
                "Leave request submitted successfully!");
        return "redirect:/leaves";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("leave", leaveRequestService.getLeaveRequestById(id));
        model.addAttribute("pageTitle", "Edit Leave Request");
        populateFormData(model);
        return "leaves/form";
    }

    @PostMapping("/update/{id}")
    public String updateLeaveRequest(
            @PathVariable Long id,
            @Valid @ModelAttribute("leave") LeaveRequestDto dto,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("pageTitle", "Edit Leave Request");
            populateFormData(model);
            return "leaves/form";
        }

        leaveRequestService.updateLeaveRequest(id, dto);
        redirectAttributes.addFlashAttribute("successMessage",
                "Leave request updated successfully!");
        return "redirect:/leaves";
    }

    @GetMapping("/approve/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String approveLeave(@PathVariable Long id,
                               RedirectAttributes redirectAttributes) {
        leaveRequestService.approveLeave(id);
        redirectAttributes.addFlashAttribute("successMessage",
                "Leave request approved!");
        return "redirect:/leaves";
    }

    @GetMapping("/reject/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String rejectLeave(@PathVariable Long id,
                              RedirectAttributes redirectAttributes) {
        leaveRequestService.rejectLeave(id);
        redirectAttributes.addFlashAttribute("successMessage",
                "Leave request rejected!");
        return "redirect:/leaves";
    }

    @GetMapping("/delete/{id}")
    public String deleteLeaveRequest(@PathVariable Long id,
                                     RedirectAttributes redirectAttributes) {
        leaveRequestService.deleteLeaveRequest(id);
        redirectAttributes.addFlashAttribute("successMessage",
                "Leave request deleted!");
        return "redirect:/leaves";
    }
}