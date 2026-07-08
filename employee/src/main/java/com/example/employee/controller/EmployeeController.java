package com.example.employee.controller;

import com.example.employee.dto.EmployeeDto;
import com.example.employee.entity.Employee;
import com.example.employee.service.DepartmentService;
import com.example.employee.service.EmployeeService;
import com.example.employee.validator.EmployeeValidator;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;
    private final DepartmentService departmentService;
    private final EmployeeValidator employeeValidator;

    private void populateFormData(Model model) {
        model.addAttribute("departments", departmentService.getAllDepartments());
        model.addAttribute("roles", Employee.Role.values());
    }

    @GetMapping
    public String listEmployees(Model model) {
        model.addAttribute("employees", employeeService.getAllEmployees());
        model.addAttribute("pageTitle", "Employees");
        return "employees/list";
    }

    @GetMapping("/new")
    public String showAddForm(Model model) {
        model.addAttribute("employee", new EmployeeDto());
        model.addAttribute("pageTitle", "Add Employee");
        populateFormData(model);
        return "employees/form";
    }

    @PostMapping("/save")
    public String saveEmployee(
            @Valid @ModelAttribute("employee") EmployeeDto dto,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        employeeValidator.validate(dto, result);

        if (result.hasErrors()) {
            model.addAttribute("pageTitle", "Add Employee");
            populateFormData(model);
            return "employees/form";
        }

        employeeService.saveEmployee(dto);
        redirectAttributes.addFlashAttribute("successMessage",
                "Employee saved successfully!");
        return "redirect:/employees";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("employee", employeeService.getEmployeeById(id));
        model.addAttribute("pageTitle", "Edit Employee");
        populateFormData(model);
        return "employees/form";
    }

    @PostMapping("/update/{id}")
    public String updateEmployee(
            @PathVariable Long id,
            @Valid @ModelAttribute("employee") EmployeeDto dto,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("pageTitle", "Edit Employee");
            populateFormData(model);
            return "employees/form";
        }

        employeeService.updateEmployee(id, dto);
        redirectAttributes.addFlashAttribute("successMessage",
                "Employee updated successfully!");
        return "redirect:/employees";
    }

    @GetMapping("/delete/{id}")
    public String deleteEmployee(@PathVariable Long id,
                                 RedirectAttributes redirectAttributes) {
        employeeService.deleteEmployee(id);
        redirectAttributes.addFlashAttribute("successMessage",
                "Employee deleted successfully!");
        return "redirect:/employees";
    }
}