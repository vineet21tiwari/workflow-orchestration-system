package com.etherium.roaster_management.service;

import com.etherium.roaster_management.dto.AttendanceOverview;
import com.etherium.roaster_management.dto.AttendanceReport;
import com.etherium.roaster_management.repository.AttendanceRepository;
import com.etherium.roaster_management.repository.ShiftAllocationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class ReportService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private ShiftAllocationRepository shiftAllocationRepository;

    // 1. Generate employee attendance report
    public AttendanceReport generateAttendanceReport(Long employeeId, LocalDate startDate, LocalDate endDate) {
        // Retrieve attendance data for the employee within the date range
        return attendanceRepository.generateAttendanceReport(employeeId, startDate, endDate);
    }

    // 2. Generate shift performance report
    public AttendanceOverview generateShiftPerformanceMetrics(LocalDateTime startDate, LocalDateTime endDate) {
        // Retrieve shift performance metrics within the date range
        return shiftAllocationRepository.getAttendanceOverview(startDate, endDate);
    }
}
