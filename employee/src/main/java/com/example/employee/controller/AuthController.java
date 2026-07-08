package com.example.employee.controller;

import com.example.employee.dto.RegistrationDto;
import com.example.employee.service.DepartmentService;
import com.example.employee.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final DepartmentService departmentService;

    // ── Login ──
    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    // ── Register ──
    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registrationDto", new RegistrationDto());
        model.addAttribute("departments", departmentService.getAllDepartments());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute("registrationDto") RegistrationDto dto,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        // Field validation errors → back to form
        if (result.hasErrors()) {
            model.addAttribute("departments", departmentService.getAllDepartments());
            return "auth/register";
        }

        // Username already taken
        if (userService.existsByUsername(dto.getUsername())) {
            result.rejectValue("username", "error.user", "Username already taken");
            model.addAttribute("departments", departmentService.getAllDepartments());
            return "auth/register";
        }

        // Email already exists
        if (userService.existsByEmail(dto.getEmail())) {
            result.rejectValue("email", "error.email", "Email already exists");
            model.addAttribute("departments", departmentService.getAllDepartments());
            return "auth/register";
        }

        // Department not selected
        if (dto.getDepartmentId() == null) {
            result.rejectValue("departmentId", "error.dept", "Please select a department");
            model.addAttribute("departments", departmentService.getAllDepartments());
            return "auth/register";
        }

        userService.registerUser(dto);
        redirectAttributes.addFlashAttribute("successMessage",
                "Registration successful! Please login.");
        return "redirect:/login";
    }
}