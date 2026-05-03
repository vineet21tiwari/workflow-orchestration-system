package com.etherium.roaster_management.controller;

import com.etherium.roaster_management.dto.AttendanceOverview;
import com.etherium.roaster_management.dto.AttendanceReport;
import com.etherium.roaster_management.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    @Autowired
    private ReportService reportService;

    // 1. Generate employee attendance report
    @GetMapping("/attendance")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<AttendanceReport> generateAttendanceReport(
            @RequestParam("employeeId") Long employeeId,
            @RequestParam("startDate") LocalDate startDate,
            @RequestParam("endDate") LocalDate endDate) {
        AttendanceReport attendanceReport = reportService.generateAttendanceReport(employeeId, startDate, endDate);
        return ResponseEntity.ok(attendanceReport);
    }

    // 2. Generate shift performance report
    @GetMapping("/shift-performance")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<AttendanceOverview> generateShiftPerformanceReport(
            @RequestParam("startDate") LocalDateTime startDate,
            @RequestParam("endDate") LocalDateTime endDate) {
        AttendanceOverview shiftPerformanceMetrics = reportService.generateShiftPerformanceMetrics(startDate, endDate);
        return ResponseEntity.ok(shiftPerformanceMetrics);
    }
}
