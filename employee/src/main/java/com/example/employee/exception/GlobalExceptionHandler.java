package com.example.employee.exception;

import com.example.employee.dto.DepartmentDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Our custom 404 — entity not found in DB
    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleResourceNotFound(ResourceNotFoundException ex, Model model) {
        log.error("Resource not found: {}", ex.getMessage());
        model.addAttribute("errorCode", "404");
        model.addAttribute("errorTitle", "Resource Not Found");
        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("pageTitle", "Not Found");
        return "error/error";
    }

    // Our custom 403 — business logic access denied
    @ExceptionHandler(com.example.employee.exception.AccessDeniedException.class)
    public String handleAccessDenied(
            com.example.employee.exception.AccessDeniedException ex, Model model) {
        log.error("Access denied: {}", ex.getMessage());
        model.addAttribute("errorCode", "403");
        model.addAttribute("errorTitle", "Access Denied");
        model.addAttribute("errorMessage",
                "You do not have permission to perform this action.");
        model.addAttribute("pageTitle", "Access Denied");
        return "error/error";
    }

    // Spring Security 403
    @ExceptionHandler(AccessDeniedException.class)
    public String handleSpringAccessDenied(AccessDeniedException ex, Model model) {
        log.error("Spring security access denied: {}", ex.getMessage());
        model.addAttribute("errorCode", "403");
        model.addAttribute("errorTitle", "Access Denied");
        model.addAttribute("errorMessage",
                "You do not have permission to access this page.");
        model.addAttribute("pageTitle", "Access Denied");
        return "error/error";
    }


    @ExceptionHandler(DuplicateDepartmentException.class)
    public String handleDuplicateException(
            DuplicateDepartmentException ex,
            Model model) {

        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("pageTitle", "Add Department");
        model.addAttribute("department", new DepartmentDto());

        return "departments/form";
    }

    // Spring MVC 404 — URL not mapped
    @ExceptionHandler(NoResourceFoundException.class)
    public String handleNoResourceFound(NoResourceFoundException ex, Model model) {
        log.error("No resource found: {}", ex.getMessage());
        model.addAttribute("errorCode", "404");
        model.addAttribute("errorTitle", "Page Not Found");
        model.addAttribute("errorMessage",
                "The page you are looking for does not exist.");
        model.addAttribute("pageTitle", "Not Found");
        return "error/error";
    }

    // 500 — Generic fallback
    @ExceptionHandler(Exception.class)
    public String handleGenericException(Exception ex, Model model) {
        log.error("Unexpected error: {}", ex.getMessage());
        model.addAttribute("errorCode", "500");
        model.addAttribute("errorTitle", "Something Went Wrong");
        model.addAttribute("errorMessage",
                "An unexpected error occurred. Please try again.");
        model.addAttribute("pageTitle", "Error");
        return "error/error";
    }
}