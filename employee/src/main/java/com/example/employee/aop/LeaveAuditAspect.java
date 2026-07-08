package com.example.employee.aop;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LeaveAuditAspect {

    private static final Logger log = LoggerFactory.getLogger(LeaveAuditAspect.class);

    // Fires after approveLeave() is called
    @After("execution(* com.example.employee.service.LeaveRequestService.approveLeave(..))")
    public void logLeaveApproval(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        log.info("✅ AUDIT — Leave request APPROVED for id: {}", args[0]);
    }

    // Fires after rejectLeave() is called
    @After("execution(* com.example.employee.service.LeaveRequestService.rejectLeave(..))")
    public void logLeaveRejection(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        log.info("❌ AUDIT — Leave request REJECTED for id: {}", args[0]);
    }

    // Fires after any leave is saved
    @After("execution(* com.example.employee.service.LeaveRequestService.saveLeaveRequest(..))")
    public void logLeaveSubmission(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        log.info("📋 AUDIT — New leave request submitted: {}", args[0]);
    }
}