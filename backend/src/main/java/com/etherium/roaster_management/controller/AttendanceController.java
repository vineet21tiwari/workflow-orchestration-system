package com.etherium.roaster_management.controller;

import com.etherium.roaster_management.entity.Attendance;
import com.etherium.roaster_management.service.AttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;



    // 1. Employee check-in
    @PostMapping("/check-in")
    @PreAuthorize("hasRole('ROLE_EMPLOYEE') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<Attendance> checkIn(@RequestParam Long employeeId, @RequestParam Long shiftId) {
        LocalDateTime checkInTime = LocalDateTime.now();
        Attendance attendance = attendanceService.employeeCheckIn(employeeId, shiftId, checkInTime);
        return ResponseEntity.ok(attendance);
    }

    // 2. Employee or Admin marks check-out
    @PutMapping("/check-out")
    @PreAuthorize("hasRole('ROLE_EMPLOYEE') or hasRole('ROLE_ADMIN')")
    public ResponseEntity<Attendance> checkOut(@RequestParam Long employeeId, @RequestParam Long shiftId) {
        LocalDateTime checkOuTime = LocalDateTime.now();
        Attendance attendance = attendanceService.employeeCheckOut(employeeId, shiftId,checkOuTime);
        return ResponseEntity.ok(attendance);
    }

    // 3. Admin marks employees as No Show
    @PutMapping("/mark-no-show")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> markNoShowForShifts(@RequestBody List<Long> shiftIds) {
        attendanceService.markNoShowForEmployees(shiftIds);
        return ResponseEntity.ok().build();
    }

    // 4. Employee views their attendance records
    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasRole('ROLE_EMPLOYEE')")
    public ResponseEntity<List<Attendance>> getEmployeeAttendance(@PathVariable Long employeeId) {
        List<Attendance> attendanceList = attendanceService.getAttendanceByEmployee(employeeId);
        return ResponseEntity.ok(attendanceList);
    }

    // 5. Employee views their attendance records within a date range
    @GetMapping("/employee/{employeeId}/date-range")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_EMPLOYEE')")
    public ResponseEntity<List<Attendance>> getAttendanceByDateRange(
            @PathVariable Long employeeId,
            @RequestParam("startDate") LocalDate startDate,
            @RequestParam("endDate") LocalDate endDate) {
        List<Attendance> attendanceList = attendanceService.getAttendanceByEmployeeAndDateRange(employeeId, startDate, endDate);
        return ResponseEntity.ok(attendanceList);
    }

    // 6. Admin views all attendance records for a specific employee and date range
    @GetMapping("/admin/employee/{employeeId}/date-range")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<List<Attendance>> getAdminAttendanceByDateRange(
            @PathVariable Long employeeId,
            @RequestParam("startDate") LocalDate startDate,
            @RequestParam("endDate") LocalDate endDate) {
        List<Attendance> attendanceList = attendanceService.getAttendanceByEmployeeAndDateRange(employeeId, startDate, endDate);
        return ResponseEntity.ok(attendanceList);
    }

    @GetMapping("/admin/all")
    @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_EMPLOYEE')")
    public ResponseEntity<Page<Attendance>> getAllAttendance(
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestParam(value = "startDate", required = false) String startDate,
            @RequestParam(value = "endDate", required = false) String endDate) {
        Page<Attendance> attendancePage = attendanceService.getFilteredAttendance(page, size, userId, startDate, endDate);
        return ResponseEntity.ok(attendancePage);
    }


}
