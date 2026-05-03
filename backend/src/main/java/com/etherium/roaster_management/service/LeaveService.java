package com.etherium.roaster_management.service;

import com.etherium.roaster_management.dto.LeaveRequest;
import com.etherium.roaster_management.entity.Employee;
import com.etherium.roaster_management.entity.EmployeeLeave;
import com.etherium.roaster_management.enums.LeaveStatus;
import com.etherium.roaster_management.exception.ResourceNotFoundException;
import com.etherium.roaster_management.repository.EmployeeRepository;
import com.etherium.roaster_management.repository.LeaveRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class LeaveService {

    @Autowired
    private LeaveRepository leaveRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    // 1. Employee requests a leave
    public EmployeeLeave requestLeave(LeaveRequest employeeLeaveRequest) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        Employee employee = employeeRepository.findByEmail(email);

        int remainingLeaves = employee.getRemainingLeaves();
        int requestedLeaveDays = employeeLeaveRequest.getEndDate().getDayOfYear() - employeeLeaveRequest.getStartDate().getDayOfYear() + 1;

        if (remainingLeaves < requestedLeaveDays) {
            throw new RuntimeException("Not enough remaining leaves.");
        }

        employee.setRemainingLeaves(remainingLeaves - requestedLeaveDays);

        EmployeeLeave employeeLeave = new EmployeeLeave();
        employeeLeave.setLeaveType(employeeLeaveRequest.getLeaveType());
        employeeLeave.setLeaveStatus(LeaveStatus.PENDING);
        employeeLeave.setDescription(employeeLeaveRequest.getDescription());
        employeeLeave.setStartDate(employeeLeaveRequest.getStartDate());
        employeeLeave.setEndDate(employeeLeaveRequest.getEndDate());
        employeeLeave.setEmployee(employee);

        employee.getLeaves().add(employeeLeave);
        employeeRepository.save(employee);

        return employeeLeave;
    }

    // 2. Admin approves or denies a leave request
    public EmployeeLeave approveOrDenyLeave(Long leaveId, boolean approve) {
        EmployeeLeave employeeLeave = leaveRepository.findById(leaveId)
                .orElseThrow(() -> new RuntimeException("Leave request not found with ID: " + leaveId));

        Employee employee = employeeLeave.getEmployee();
        int requestedLeaveDays = employeeLeave.getEndDate().getDayOfYear() - employeeLeave.getStartDate().getDayOfYear() + 1;

        if (approve) {
            employeeLeave.setLeaveStatus(LeaveStatus.APPROVED);
        } else {
            employee.setRemainingLeaves(employee.getRemainingLeaves() + requestedLeaveDays);
            employeeRepository.save(employee);
            employeeLeave.setLeaveStatus(LeaveStatus.DENIED);
        }

        return leaveRepository.save(employeeLeave);
    }

    // 3. Admin views all leave requests with filters
    public Page<EmployeeLeave> getAllLeaveRequests(Pageable pageable, LeaveStatus status, LocalDateTime startDate, LocalDateTime endDate) {
        if (status != null) {
            return leaveRepository.findByLeaveStatusAndDateRange(status, startDate, endDate, pageable);
        } else {
            return leaveRepository.findAll(pageable);
        }
    }

    public List<EmployeeLeave> getLeaveRequestsByUserId(Long userId) {
        Employee employee = employeeRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        return employee.getLeaves();
    }


}
