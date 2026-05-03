package com.etherium.roaster_management.controller;

import com.etherium.roaster_management.dto.AdminDashboardData;
import com.etherium.roaster_management.dto.AttendanceOverview;
import com.etherium.roaster_management.service.AdminDashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/admin-dashboard")
public class AdminDashboardController {

    @Autowired
    private AdminDashboardService adminDashboardService;

    // 1. Get admin dashboard data (shifts, leaves, availability)
    @GetMapping("/dashboard-data")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<AdminDashboardData> getDashboardData() {
        AdminDashboardData dashboardData = adminDashboardService.getDashboardData();
        return ResponseEntity.ok(dashboardData);
    }

    // 2. Get weekly attendance overview
    @GetMapping("/attendance-overview")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_EMPLOYEE')")
    public ResponseEntity<AttendanceOverview> getWeeklyAttendanceOverview(
            @RequestParam("startDate") LocalDateTime startDate,
            @RequestParam("endDate") LocalDateTime endDate,
            @RequestParam(required = false) Long userId) {

        AttendanceOverview attendanceOverview = adminDashboardService.getWeeklyAttendanceOverview(startDate, endDate, userId);
        return ResponseEntity.ok(attendanceOverview);
    }
}
