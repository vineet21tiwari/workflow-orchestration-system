package com.etherium.roaster_management.controller;

import com.etherium.roaster_management.dto.LeaveRequest;
import com.etherium.roaster_management.entity.EmployeeLeave;
import com.etherium.roaster_management.enums.LeaveStatus;
import com.etherium.roaster_management.service.LeaveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/leaves")
public class LeaveController {

    @Autowired
    private LeaveService leaveService;

    // 1. Employee requests a leave
    @PostMapping("/request")
    @PreAuthorize("hasRole('ROLE_EMPLOYEE')")
    public ResponseEntity<EmployeeLeave> requestLeave(@RequestBody LeaveRequest leaveRequest) {
        EmployeeLeave employeeLeave = leaveService.requestLeave(leaveRequest);
        return ResponseEntity.ok(employeeLeave);
    }

    // 2. Admin approves or denies a leave request
    @PostMapping("/approve/{leaveId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<EmployeeLeave> approveLeave(@PathVariable Long leaveId, @RequestParam boolean approve) {
        EmployeeLeave employeeLeave = leaveService.approveOrDenyLeave(leaveId, approve);
        return ResponseEntity.ok(employeeLeave);
    }

    // 3. Admin views all leave requests with filters
    @GetMapping("/all")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Page<EmployeeLeave>> getAllLeaveRequests(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) LeaveStatus status,
            @RequestParam(required = false) OffsetDateTime startDate,
            @RequestParam(required = false) OffsetDateTime endDate) {

        // Convert OffsetDateTime to LocalDateTime
        LocalDateTime startDateTime = startDate != null ? startDate.toLocalDateTime() : null;
        LocalDateTime endDateTime = endDate != null ? endDate.toLocalDateTime() : null;
        Page<EmployeeLeave> employeeLeaveRequests = leaveService.getAllLeaveRequests(
                PageRequest.of(page, size), status, startDateTime, endDateTime);

        return ResponseEntity.ok(employeeLeaveRequests);
    }

    // 4. Get all leave requests for a logged-in user with optional status filter
    @GetMapping("/{userId}")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_EMPLOYEE')")
    public ResponseEntity<List<EmployeeLeave>> getUserLeaveRequests(
            @PathVariable Long userId) {
       List<EmployeeLeave> employeeLeaves = leaveService.getLeaveRequestsByUserId(
                userId);
        return ResponseEntity.ok(employeeLeaves);
    }
}
