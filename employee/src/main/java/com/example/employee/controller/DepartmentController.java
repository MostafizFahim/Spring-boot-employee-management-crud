package com.example.employee.controller;

import com.example.employee.dto.DepartmentDto;
import com.example.employee.exception.DuplicateDepartmentException;
import com.example.employee.service.DepartmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentService departmentService;


    @GetMapping
    public String listDepartments(Model model) {
        model.addAttribute("departments", departmentService.getAllDepartments());
        model.addAttribute("pageTitle", "Departments");
        return "departments/list";
    }

    @GetMapping("/new")
    public String showAddForm(Model model) {
        model.addAttribute("department", new DepartmentDto());
        model.addAttribute("pageTitle", "Add Department");
        return "departments/form";
    }

    @PostMapping("/save")
    public String saveDepartment(
            @Valid @ModelAttribute("department") DepartmentDto dto,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("pageTitle", "Add Department");
            return "departments/form";
        }

        departmentService.saveDepartment(dto);

        redirectAttributes.addFlashAttribute("successMessage",
                "Department saved successfully!");

        return "redirect:/departments";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("department", departmentService.getDepartmentById(id));
        model.addAttribute("pageTitle", "Edit Department");
        return "departments/form";
    }

    @PostMapping("/update/{id}")
    public String updateDepartment(
            @PathVariable Long id,
            @Valid @ModelAttribute("department") DepartmentDto dto,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            model.addAttribute("pageTitle", "Edit Department");
            return "departments/form";
        }

        departmentService.updateDepartment(id, dto);
        redirectAttributes.addFlashAttribute("successMessage",
                "Department updated successfully!");
        return "redirect:/departments";
    }

    @GetMapping("/delete/{id}")
    public String deleteDepartment(@PathVariable Long id,
                                   RedirectAttributes redirectAttributes) {
        departmentService.deleteDepartment(id);
        redirectAttributes.addFlashAttribute("successMessage",
                "Department deleted successfully!");
        return "redirect:/departments";
    }
}